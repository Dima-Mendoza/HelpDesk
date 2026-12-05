package helpdesk.repository.jdbc;
import helpdesk.config.DatabaseConfig;
import helpdesk.model.TicketComment;
import helpdesk.repository.CommentRepository;
import java.sql.*;
import java.util.*;

public class JdbcCommentRepository implements CommentRepository {
    @Override
    public TicketComment add(TicketComment comment) {
        String sql = "INSERT INTO ticket_comments(ticket_id,author_id,text,internal) VALUES (?,?,?,?) RETURNING id,created_at";
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, comment.getTicketId());
            ps.setLong(2, comment.getAuthorId());
            ps.setString(3, comment.getText());
            ps.setBoolean(4, comment.getInternal());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new TicketComment(rs.getLong("id"), comment.getTicketId(), comment.getAuthorId(), comment.getText(),
                        comment.getInternal(), rs.getTimestamp("created_at").toLocalDateTime(), comment.getAuthorName());
            }
        } catch (SQLException e) { throw new RuntimeException("Ошибка добавления комментария", e); }
    }
    private List<TicketComment> find(long ticketId, boolean externalOnly) {
        String sql = """
                SELECT c.*, u.name AS author_name FROM ticket_comments c
                JOIN users u ON u.id=c.author_id
                WHERE c.ticket_id=? AND (?=false OR c.internal=false) ORDER BY c.id
                """;
        List<TicketComment> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, ticketId);
            ps.setBoolean(2, externalOnly);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new TicketComment(rs.getLong("id"), ticketId, rs.getLong("author_id"), rs.getString("text"),
                        rs.getBoolean("internal"), rs.getTimestamp("created_at").toLocalDateTime(), rs.getString("author_name")));
            }
            return result;
        } catch (SQLException e) { throw new RuntimeException("Ошибка чтения комментариев", e); }
    }
    public List<TicketComment> findByTicketId(long id) { return find(id, false); }
    public List<TicketComment> findExternalByTicketId(long id) { return find(id, true); }
}
