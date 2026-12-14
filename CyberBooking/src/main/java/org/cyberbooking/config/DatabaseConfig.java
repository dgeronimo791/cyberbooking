package org.cyberbooking.config;

import java.io.*;
import java.sql.*;
import java.util.Properties;

public final class DatabaseConfig {
    private final Properties properties = new Properties();

    public DatabaseConfig() throws IOException {
        try (InputStream input = DatabaseConfig.class.getResourceAsStream("/database.properties")) {
            if (input == null) throw new IOException("database.properties не найден");
            properties.load(input);
        }
    }

    private String value(String environment, String property) {
        String override = System.getenv(environment);
        return override == null ? properties.getProperty(property) : override;
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(value("CB_DB_URL", "db.url"),
                value("CB_DB_USER", "db.user"), value("CB_DB_PASSWORD", "db.password"));
    }
}
