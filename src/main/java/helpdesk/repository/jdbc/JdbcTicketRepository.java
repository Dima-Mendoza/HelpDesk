package helpdesk.repository.jdbc;

import helpdesk.config.DatabaseConfig;
import helpdesk.model.*;
import helpdesk.repository.TicketRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTicketRepository implements TicketRepository {
    // Один mapper для всех SELECT заявок.
    private Ticket mapTicket(ResultSet rs) throws SQLException {
        Timestamp closed = rs.getTimestamp("closed_at");
        return new Ticket(rs.getLong("id"), rs.getString("title"), rs.getString("description"),
                TicketStatus.valueOf(rs.getString("status")), TicketPriority.valueOf(rs.getString("priority")),
                rs.getLong("customer_id"), rs.getObject("assignee_id", Long.class),
                rs.getObject("category_id", Long.class), rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime(), closed == null ? null : closed.toLocalDateTime());
    }

    @Override
    public Ticket save(Ticket ticket) {
        String sql = """
                INSERT INTO tickets(title, description, priority, customer_id, category_id)
                VALUES (?, ?, ?::ticket_priority, ?, ?) RETURNING *
                """;
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                checkCategory(connection, ticket.getCategoryId());
                ps.setString(1, ticket.getTitle());
                ps.setString(2, ticket.getDescription());
                ps.setString(3, ticket.getPriority().name());
                ps.setLong(4, ticket.getCustomerId());
                ps.setObject(5, ticket.getCategoryId(), Types.BIGINT);
                Ticket saved;
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    saved = mapTicket(rs);
                }
                addHistory(connection, saved.getId(), null, TicketStatus.NEW, saved.getCustomerId());
                connection.commit();
                return saved;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось создать заявку", e);
        }
    }

    // Блокировка категории на время INSERT исключает параллельную деактивацию.
    private void checkCategory(Connection connection, Long categoryId) throws SQLException {
        if (categoryId == null) return;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT active FROM categories WHERE id = ? FOR SHARE")) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("active")) {
                    throw new IllegalArgumentException("Категория не найдена или неактивна");
                }
            }
        }
    }

    private List<Ticket> select(String sql, Object... parameters) {
        List<Ticket> tickets = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tickets.add(mapTicket(rs));
            }
            return tickets;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения заявок", e);
        }
    }
    @Override
    public Optional<Ticket> findById(long id) {
        List<Ticket> result = select("SELECT * FROM tickets WHERE id = ?", id);
        if (result.isEmpty()) return Optional.empty();
        return Optional.of(result.get(0));
    }
    @Override
    public List<Ticket> findAll() {
        return select("SELECT * FROM tickets ORDER BY id");
    }
    @Override
    public List<Ticket> findByStatus(TicketStatus status) {
        return select("SELECT * FROM tickets WHERE status = ?::ticket_status ORDER BY id", status.name());
    }
    @Override
    public List<Ticket> findByStatusAndPriority(TicketStatus status, TicketPriority priority) {
        return select("SELECT * FROM tickets WHERE status = ?::ticket_status AND priority = ?::ticket_priority ORDER BY id",
                status.name(), priority.name());
    }
    @Override
    public List<Ticket> search(String text) {
        String pattern = "%" + text + "%";
        return select("SELECT * FROM tickets WHERE title ILIKE ? OR description ILIKE ? ORDER BY id", pattern, pattern);
    }

    // Обычное редактирование не меняет статус, исполнителя и историю.
    @Override
    public void update(Ticket ticket) {
        String sql = "UPDATE tickets SET title=?, description=?, priority=?::ticket_priority, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getDescription());
            ps.setString(3, ticket.getPriority().name());
            ps.setLong(4, ticket.getId());
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("Заявка не найдена");
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка редактирования заявки", e);
        }
    }
    @Override
    public boolean deleteById(long id) {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM tickets WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления заявки", e);
        }
    }

    @Override
    public void changeStatus(long id, TicketStatus status, long changedBy) {
        transition(id, status, changedBy, null);
    }
    @Override
    public void assignTicket(long id, long agentId) {
        transition(id, TicketStatus.IN_PROGRESS, agentId, agentId);
    }

    // Одна транзакция: блокировка строки, проверка, UPDATE, INSERT истории.
    private void transition(long id, TicketStatus next, long changedBy, Long agentId) {
        String updateSql = """
                UPDATE tickets SET status = ?::ticket_status,
                    assignee_id = COALESCE(?, assignee_id), updated_at = CURRENT_TIMESTAMP,
                    closed_at = CASE WHEN ?::ticket_status = 'CLOSED' THEN CURRENT_TIMESTAMP ELSE NULL END
                WHERE id = ?
                """;
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Ticket old;
                try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM tickets WHERE id = ? FOR UPDATE")) {
                    ps.setLong(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Заявка не найдена");
                        old = mapTicket(rs);
                    }
                }
                if (agentId != null && old.getStatus() != TicketStatus.NEW) {
                    throw new IllegalStateException("Назначать можно только новую заявку");
                }
                old.validateTransition(next);
                try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
                    ps.setString(1, next.name());
                    ps.setObject(2, agentId, Types.BIGINT);
                    ps.setString(3, next.name());
                    ps.setLong(4, id);
                    ps.executeUpdate();
                }
                addHistory(connection, id, old.getStatus(), next, changedBy);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка смены статуса; транзакция отменена", e);
        }
    }
    private void addHistory(Connection connection, long id, TicketStatus old, TicketStatus next, long actor) throws SQLException {
        String sql = "INSERT INTO ticket_status_history(ticket_id,old_status,new_status,changed_by_id) VALUES (?,?::ticket_status,?::ticket_status,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setString(2, old == null ? null : old.name());
            ps.setString(3, next.name());
            ps.setLong(4, actor);
            ps.executeUpdate();
        }
    }
    @Override
    public List<TicketStatusHistory> findHistory(long id) {
        List<TicketStatusHistory> history = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM ticket_status_history WHERE ticket_id=? ORDER BY id")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String old = rs.getString("old_status");
                    history.add(new TicketStatusHistory(rs.getLong("id"), id,
                            old == null ? null : TicketStatus.valueOf(old), TicketStatus.valueOf(rs.getString("new_status")),
                            rs.getObject("changed_by_id", Long.class), rs.getTimestamp("changed_at").toLocalDateTime()));
                }
            }
            return history;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения истории", e);
        }
    }
    @Override
    public List<String> findDetails() {
        String sql = """
                SELECT t.*, customer.name AS customer_name, assignee.name AS assignee_name, c.name AS category_name
                FROM tickets t JOIN users customer ON customer.id=t.customer_id
                LEFT JOIN users assignee ON assignee.id=t.assignee_id
                LEFT JOIN categories c ON c.id=t.category_id ORDER BY t.id
                """;
        List<String> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add("#" + rs.getLong("id") + " | " + rs.getString("title") + " | " + rs.getString("status") +
                        " | " + rs.getString("priority") + " | клиент: " + rs.getString("customer_name") +
                        " | исполнитель: " + rs.getString("assignee_name") + " | категория: " + rs.getString("category_name") +
                        " | создана: " + rs.getTimestamp("created_at") + " | изменена: " + rs.getTimestamp("updated_at") +
                        " | закрыта: " + rs.getTimestamp("closed_at"));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка JOIN", e);
        }
    }
    @Override
    public List<String> getStatistics() {
        List<String> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT status, COUNT(*) AS total FROM tickets GROUP BY status ORDER BY status");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(rs.getString("status") + ": " + rs.getLong("total"));
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка статистики", e);
        }
    }
}
