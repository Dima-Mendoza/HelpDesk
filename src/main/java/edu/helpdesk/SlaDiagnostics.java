package edu.helpdesk;

import edu.helpdesk.config.Database;
import edu.helpdesk.model.Ticket;
import edu.helpdesk.model.TicketPriority;
import edu.helpdesk.model.TicketStatus;
import edu.helpdesk.repository.jdbc.JdbcCommentRepository;
import edu.helpdesk.repository.jdbc.JdbcTicketRepository;
import edu.helpdesk.repository.jdbc.JdbcUserRepository;
import edu.helpdesk.service.TicketService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/** Independent checks of the extension; the original Diagnostics is unchanged. */
public class SlaDiagnostics {
    private final TicketService service = new TicketService(
            new JdbcTicketRepository(), new JdbcUserRepository(), new JdbcCommentRepository());
    private final List<Long> createdIds = new ArrayList<>();
    private int passed;
    private int failed;

    public static void main(String[] args) throws Exception {
        SlaDiagnostics checks = new SlaDiagnostics();
        try {
            checks.check("SLA: 4 приоритета, сроки 1/4/8/24 ч", checks::deadlines);
            checks.check("SLA: просроченные NEW и IN_PROGRESS включены", checks::overdueOpen);
            checks.check("SLA: будущие сроки, RESOLVED и CLOSED исключены", checks::excludedTickets);
            checks.check("Пагинация: LIMIT/OFFSET и проверка параметров", checks::pagination);
            checks.check("Жизненный цикл и rollback при ошибке FK", checks::rollbackAndLifecycle);
        } finally {
            checks.cleanup();
        }
        System.out.println("Итог дополнительных проверок: PASS=" + checks.passed + ", FAIL=" + checks.failed);
        if (checks.failed > 0) throw new IllegalStateException("Есть ошибки диагностики");
    }

    private Ticket create(TicketPriority priority) {
        Ticket ticket = service.createTicket("SLA diagnostic", "Temporary test ticket", priority, 1, 1L);
        createdIds.add(ticket.getId());
        return ticket;
    }

    private void deadlines() {
        TicketPriority[] priorities = {TicketPriority.CRITICAL, TicketPriority.HIGH, TicketPriority.MEDIUM, TicketPriority.LOW};
        int[] hours = {1, 4, 8, 24};
        for (int i = 0; i < priorities.length; i++) {
            OffsetDateTime before = OffsetDateTime.now(ZoneOffset.UTC).plusHours(hours[i]).minusSeconds(1);
            Ticket ticket = create(priorities[i]);
            OffsetDateTime after = OffsetDateTime.now(ZoneOffset.UTC).plusHours(hours[i]).plusSeconds(1);
            OffsetDateTime due = service.find(ticket.getId()).getDueAt();
            require(due != null && !due.isBefore(before) && !due.isAfter(after), "Неверный дедлайн " + priorities[i]);
        }
    }

    private void overdueOpen() throws Exception {
        Ticket first = create(TicketPriority.HIGH);
        Ticket second = create(TicketPriority.CRITICAL);
        service.changeStatus(second.getId(), TicketStatus.IN_PROGRESS, 2);
        setPast(first.getId());
        setPast(second.getId());
        List<Ticket> overdue = service.findOverdue();
        require(contains(overdue, first.getId()) && contains(overdue, second.getId()), "Открытая просроченная заявка пропущена");
    }

    private void excludedTickets() throws Exception {
        Ticket future = create(TicketPriority.LOW);
        Ticket resolved = create(TicketPriority.HIGH);
        Ticket closed = create(TicketPriority.HIGH);
        service.changeStatus(resolved.getId(), TicketStatus.IN_PROGRESS, 2);
        service.changeStatus(resolved.getId(), TicketStatus.RESOLVED, 2);
        service.changeStatus(closed.getId(), TicketStatus.IN_PROGRESS, 2);
        service.changeStatus(closed.getId(), TicketStatus.RESOLVED, 2);
        service.changeStatus(closed.getId(), TicketStatus.CLOSED, 2);
        setPast(resolved.getId());
        setPast(closed.getId());
        List<Ticket> overdue = service.findOverdue();
        require(!contains(overdue, future.getId()) && !contains(overdue, resolved.getId()) && !contains(overdue, closed.getId()), "В списке лишняя заявка");
    }

    private void pagination() {
        List<Ticket> all = service.findAll();
        List<Ticket> page = service.findPage(2, 2);
        require(all.size() >= 4 && page.size() == 2, "Для проверки нужны минимум 4 заявки");
        require(page.get(0).getId() == all.get(2).getId() && page.get(1).getId() == all.get(3).getId(), "Неверное смещение");
        boolean rejected = false;
        try {
            service.findPage(0, 2);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        require(rejected, "Нулевая страница должна отклоняться");
    }

    private void rollbackAndLifecycle() throws Exception {
        Ticket ticket = create(TicketPriority.MEDIUM);
        long id = ticket.getId();
        System.out.println("  До ошибки: " + service.find(id).getStatus());
        boolean rejected = false;
        try {
            new JdbcTicketRepository().changeStatusAndRecordHistory(id, TicketStatus.NEW, TicketStatus.IN_PROGRESS, -1);
        } catch (edu.helpdesk.exception.DataAccessException e) {
            if (e.getCause() instanceof java.sql.SQLException) {
                java.sql.SQLException cause = (java.sql.SQLException) e.getCause();
                rejected = "23503".equals(cause.getSQLState());
            }
        }
        require(rejected, "Ожидалась ошибка внешнего ключа (23503)");
        TicketStatus after = service.find(id).getStatus();
        System.out.println("  После rollback: " + after);
        require(after == TicketStatus.NEW, "Статус не откатился");
        require(historyCount(id) == 0, "После rollback осталась история");
        service.changeStatus(id, TicketStatus.IN_PROGRESS, 2);
        service.changeStatus(id, TicketStatus.RESOLVED, 2);
        service.changeStatus(id, TicketStatus.CLOSED, 2);
        require(service.find(id).getStatus() == TicketStatus.CLOSED && historyCount(id) == 3, "Жизненный цикл или история нарушены");
        System.out.println("  После корректных переходов: CLOSED, история: 3 записи");
    }

    private int historyCount(long id) throws Exception {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM ticket_status_history WHERE ticket_id = ?")) {
            ps.setLong(1, id);
            try (var rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void setPast(long id) throws Exception {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE tickets SET due_at = CURRENT_TIMESTAMP - INTERVAL '1 hour' WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private boolean contains(List<Ticket> list, long id) {
        for (Ticket ticket : list) {
            if (ticket.getId() == id) return true;
        }
        return false;
    }

    private void cleanup() throws Exception {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tickets WHERE id = ?")) {
            for (Long id : createdIds) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        }
    }

    private void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private void check(String name, CheckedAction action) {
        try {
            action.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface CheckedAction {
        void run() throws Exception;
    }
}
