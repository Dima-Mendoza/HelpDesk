package edu.helpdesk.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5433/helpdesk_debug";
    private static final String DEFAULT_USER = "helpdesk_debug";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Задайте DB_PASSWORD");
        }
        return DriverManager.getConnection(
                env("DB_URL", DEFAULT_URL),
                env("DB_USER", DEFAULT_USER),
                password
        );
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
