package helpdesk.repository.jdbc;

import helpdesk.config.DatabaseConfig;
import helpdesk.model.*;
import helpdesk.repository.UserRepository;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class JdbcUserRepository implements UserRepository {
    private User mapUser(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        Long department = rs.getObject("department_id", Long.class);
        boolean active = rs.getBoolean("active");
        LocalDateTime created = rs.getTimestamp("created_at").toLocalDateTime();
        UserRole role = UserRole.valueOf(rs.getString("role"));
        if (role == UserRole.CUSTOMER) return new Customer(id, name, email, department, active, created);
        if (role == UserRole.SUPPORT_AGENT) return new SupportAgent(id, name, email, department, active, created);
        return new Administrator(id, name, email, department, active, created);
    }
    @Override
    public User save(User user) {
        String sql = "INSERT INTO users(name,email,role,department_id,active) VALUES (?, ?, ?::user_role, ?, ?) RETURNING *";
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole().name());
            ps.setObject(4, user.getDepartmentId(), Types.BIGINT);
            ps.setBoolean(5, user.getActive());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapUser(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка создания пользователя", e);
        }
    }
    private List<User> select(String sql, Object... parameters) {
        List<User> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) ps.setObject(i + 1, parameters[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapUser(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска пользователя", e);
        }
    }
    @Override
    public Optional<User> findById(long id) {
        List<User> result = select("SELECT * FROM users WHERE id=?", id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
    @Override
    public Optional<User> findByEmail(String email) {
        List<User> result = select("SELECT * FROM users WHERE email=?", email);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
    @Override
    public List<User> findAll() { return select("SELECT * FROM users ORDER BY id"); }
    @Override
    public void update(User user) {
        String sql = "UPDATE users SET name=?,email=?,department_id=?,active=? WHERE id=?";
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setObject(3, user.getDepartmentId(), Types.BIGINT);
            ps.setBoolean(4, user.getActive());
            ps.setLong(5, user.getId());
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("Пользователь не найден");
        } catch (SQLException e) { throw new RuntimeException("Ошибка обновления пользователя", e); }
    }
    @Override
    public boolean deleteById(long id) {
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException("Ошибка удаления пользователя", e); }
    }
}
