package helpdesk;

import helpdesk.config.DatabaseConfig;
import helpdesk.model.*;
import helpdesk.repository.*;
import helpdesk.repository.jdbc.*;
import helpdesk.service.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Запускать только на учебной базе. Временные записи удаляются в finally.
public class IntegrationChecks {
    private static int passed = 0;
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
        passed++;
    }
    private static Ticket create(TicketService service, long customer, Long category) {
        return service.createTicket("Test Wi-Fi", "Integration check", TicketPriority.HIGH, customer, category);
    }
    public static void main(String[] args) throws SQLException {
        TicketRepository tickets = new JdbcTicketRepository();
        UserRepository users = new JdbcUserRepository();
        CatalogRepository catalog = new JdbcCatalogRepository();
        CommentRepository comments = new JdbcCommentRepository();
        TicketService service = new TicketService(tickets, users, catalog, comments, new ConsoleNotificationService());
        long customer = users.findByEmail("anna@example.org").orElseThrow().getId();
        long agent = users.findByEmail("sergey.net@example.org").orElseThrow().getId();
        List<Long> temporary = new ArrayList<>();
        Long testUser = null;
        Long testCategory = null;
        try {
            check(users.findByEmail("anna@example.org").isPresent(), "existing email");
            check(users.findByEmail("never-present-" + System.nanoTime() + "@example.org").isEmpty(), "missing email");
            String email = "test-" + System.nanoTime() + "@example.org";
            User saved = users.save(new Customer(null, "Test", email, null, true, null));
            testUser = saved.getId();
            check(users.findById(testUser).isPresent(), "user INSERT/SELECT");
            users.update(new Customer(testUser, "Edited", email, null, true, saved.getCreatedAt()));
            check(users.findById(testUser).orElseThrow().getName().equals("Edited"), "user UPDATE");
            Ticket t = create(service, customer, null);
            long id = t.getId(); temporary.add(id);
            check(id > 0 && tickets.findById(id).orElseThrow().getStatus() == TicketStatus.NEW, "INSERT and ID from PostgreSQL");
            check(tickets.findHistory(id).size() == 1, "initial history");
            boolean filterFound = false;
            for (Ticket item : tickets.findByStatusAndPriority(TicketStatus.NEW, TicketPriority.HIGH)) {
                if (item.getId() == id) filterFound = true;
            }
            check(filterFound, "status + priority");
            boolean rejected = false;
            try { service.assignTicket(id, customer); } catch (IllegalArgumentException e) { rejected = true; }
            check(rejected && tickets.findById(id).orElseThrow().getStatus() == TicketStatus.NEW, "role validation");
            rejected = false;
            try { service.changeStatus(id, TicketStatus.CLOSED, agent); } catch (IllegalStateException e) { rejected = true; }
            check(rejected, "invalid NEW -> CLOSED");
            // Несуществующий автор истории вызовет FK-ошибку ПОСЛЕ UPDATE.
            // Вызываем repository напрямую, чтобы проверить именно rollback, а не проверку service.
            boolean fkFailure = false;
            try { tickets.changeStatus(id, TicketStatus.CANCELLED, -1); }
            catch (RuntimeException e) {
                if (e.getCause() instanceof SQLException && "23503".equals(((SQLException) e.getCause()).getSQLState())) fkFailure = true;
                else throw e;
            }
            check(fkFailure, "FK error between UPDATE and history INSERT");
            check(tickets.findById(id).orElseThrow().getStatus() == TicketStatus.NEW && tickets.findHistory(id).size() == 1,
                    "ROLLBACK restored status and history");
            service.assignTicket(id, agent);
            check(tickets.findById(id).orElseThrow().getAssigneeId() == agent && tickets.findHistory(id).size() == 2, "assignment and history");
            service.addComment(id, customer, "External", false);
            service.addComment(id, agent, "Internal", true);
            check(service.readComments(id, customer).size() == 1 && service.readComments(id, agent).size() == 2, "comment visibility");
            service.changeStatus(id, TicketStatus.RESOLVED, agent);
            service.changeStatus(id, TicketStatus.CLOSED, agent);
            Ticket closed = tickets.findById(id).orElseThrow();
            check(closed.getClosedAt() != null && tickets.findHistory(id).size() == 4, "closed lifecycle");
            rejected = false;
            try { service.changeStatus(id, TicketStatus.CANCELLED, customer); } catch (IllegalStateException e) { rejected = true; }
            check(rejected, "CLOSED cannot be cancelled");
            Ticket other = create(service, customer, null); temporary.add(other.getId());
            service.changeStatus(other.getId(), TicketStatus.CANCELLED, customer);
            check(tickets.findById(other.getId()).orElseThrow().getStatus() == TicketStatus.CANCELLED, "NEW -> CANCELLED");
            Ticket third = create(service, customer, null); temporary.add(third.getId());
            service.assignTicket(third.getId(), agent);
            service.changeStatus(third.getId(), TicketStatus.CANCELLED, customer);
            check(tickets.findById(third.getId()).orElseThrow().getStatus() == TicketStatus.CANCELLED, "IN_PROGRESS -> CANCELLED");
            tickets.update(new Ticket(id, "Edited Wi-Fi", closed.getDescription(), closed.getStatus(), closed.getPriority(),
                    closed.getCustomerId(), closed.getAssigneeId(), closed.getCategoryId(), closed.getCreatedAt(), closed.getUpdatedAt(), closed.getClosedAt()));
            Ticket edited = tickets.findById(id).orElseThrow();
            check(edited.getTitle().equals("Edited Wi-Fi") && !edited.getUpdatedAt().isBefore(closed.getUpdatedAt()), "UPDATE and updated_at");
            boolean found = false;
            for (Ticket item : tickets.search("EDITED WI-FI")) if (item.getId() == id) found = true;
            check(found, "ILIKE search");
            // Отдельная временная категория: исходные seed-данные не меняются.
            try (Connection c = DatabaseConfig.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO categories(name) VALUES (?) RETURNING id")) {
                ps.setString(1, "Test-" + System.nanoTime());
                try (ResultSet rs = ps.executeQuery()) { rs.next(); testCategory = rs.getLong(1); }
            }
            catalog.deactivateCategory(testCategory);
            rejected = false;
            try { Ticket unexpected = create(service, customer, testCategory); temporary.add(unexpected.getId()); }
            catch (IllegalArgumentException e) { rejected = true; }
            check(rejected && !catalog.findCategoryById(testCategory).orElseThrow().getActive(), "inactive category rejected");
            check(tickets.deleteById(id) && tickets.findById(id).isEmpty() && comments.findByTicketId(id).isEmpty(), "DELETE and CASCADE");
            check(users.deleteById(testUser), "user DELETE"); testUser = null;
            System.out.println("Passed: " + passed);
        } finally {
            for (long id : temporary) tickets.deleteById(id);
            if (testUser != null) users.deleteById(testUser);
            if (testCategory != null) {
                try (Connection c = DatabaseConfig.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM categories WHERE id=?")) {
                    ps.setLong(1, testCategory); ps.executeUpdate();
                }
            }
        }
    }
}
