package helpdesk.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/helpdesk_db");
        String user = System.getenv().getOrDefault("DB_USER", "helpdesk_app");
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Укажите переменную DB_PASSWORD");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
