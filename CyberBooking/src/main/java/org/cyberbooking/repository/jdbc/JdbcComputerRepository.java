package org.cyberbooking.repository.jdbc;

import org.cyberbooking.config.DatabaseConfig;
import org.cyberbooking.model.*;
import java.sql.*;

public final class JdbcComputerRepository extends JdbcRepository<Computer> {
    public JdbcComputerRepository(DatabaseConfig database) {
        super(database, "computers", """
                INSERT INTO computers (id, name, category) VALUES (?, ?, ?) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, category = EXCLUDED.category
                """);
    }

    @Override
    protected void bind(PreparedStatement statement, Computer e) throws SQLException {
        statement.setLong(1, e.id());
        statement.setString(2, e.name());
        statement.setString(3, e.category().name());
    }

    @Override
    protected Computer map(ResultSet row) throws SQLException {
        return new Computer(row.getLong("id"), row.getString("name"), Category.valueOf(row.getString("category")));
    }
}
