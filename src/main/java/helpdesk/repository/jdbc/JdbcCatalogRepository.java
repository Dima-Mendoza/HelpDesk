package helpdesk.repository.jdbc;
import helpdesk.config.DatabaseConfig;
import helpdesk.model.*;
import helpdesk.repository.CatalogRepository;
import java.sql.*;
import java.util.*;

public class JdbcCatalogRepository implements CatalogRepository {
    private List<Category> categories(String sql, Long id) {
        List<Category> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new Category(rs.getLong("id"), rs.getString("name"), rs.getString("description"),
                        TicketPriority.valueOf(rs.getString("default_priority")), rs.getBoolean("active")));
            }
            return result;
        } catch (SQLException e) { throw new RuntimeException("Ошибка чтения категорий", e); }
    }
    public List<Category> findAllCategories() { return categories("SELECT * FROM categories ORDER BY id", null); }
    public Optional<Category> findCategoryById(long id) {
        List<Category> result = categories("SELECT * FROM categories WHERE id=?", id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
    private List<Department> departments(String sql, Long id) {
        List<Department> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new Department(rs.getLong("id"), rs.getString("name"), rs.getString("description"), rs.getTimestamp("created_at").toLocalDateTime()));
            }
            return result;
        } catch (SQLException e) { throw new RuntimeException("Ошибка чтения подразделений", e); }
    }
    public List<Department> findAllDepartments() { return departments("SELECT * FROM departments ORDER BY id", null); }
    public Optional<Department> findDepartmentById(long id) {
        List<Department> result = departments("SELECT * FROM departments WHERE id=?", id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
    public void deactivateCategory(long id) {
        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement("UPDATE categories SET active=false WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("Категория не найдена");
        } catch (SQLException e) { throw new RuntimeException("Ошибка деактивации категории", e); }
    }
}
