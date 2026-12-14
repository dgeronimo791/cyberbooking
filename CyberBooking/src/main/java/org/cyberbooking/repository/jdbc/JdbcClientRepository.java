package org.cyberbooking.repository.jdbc;

import org.cyberbooking.config.DatabaseConfig;
import org.cyberbooking.model.*;
import java.sql.*;

public final class JdbcClientRepository extends JdbcRepository<Client> {
    public JdbcClientRepository(DatabaseConfig database) {
        super(database, "clients", """
                INSERT INTO clients (id, name, phone) VALUES (?, ?, ?) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, phone = EXCLUDED.phone
                """);
    }

    @Override
    protected void bind(PreparedStatement statement, Client e) throws SQLException {
        statement.setLong(1, e.id());
        statement.setString(2, e.name());
        statement.setString(3, e.phone());
    }

    @Override
    protected Client map(ResultSet row) throws SQLException {
        return new Client(row.getLong("id"), row.getString("name"), row.getString("phone"));
    }
}
