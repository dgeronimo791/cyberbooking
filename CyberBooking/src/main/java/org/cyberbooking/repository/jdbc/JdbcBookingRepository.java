package org.cyberbooking.repository.jdbc;

import org.cyberbooking.config.DatabaseConfig;
import org.cyberbooking.model.*;
import java.sql.*;

public final class JdbcBookingRepository extends JdbcRepository<Booking> {
    public JdbcBookingRepository(DatabaseConfig database) {
        super(database, "bookings", """
                INSERT INTO bookings (id, client_id, computer_id, start_time, end_time, price, status) VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (id) DO UPDATE SET client_id = EXCLUDED.client_id, computer_id = EXCLUDED.computer_id, start_time = EXCLUDED.start_time, end_time = EXCLUDED.end_time, price = EXCLUDED.price, status = EXCLUDED.status
                """);
    }

    @Override
    protected void bind(PreparedStatement statement, Booking e) throws SQLException {
        statement.setLong(1, e.id());
        statement.setLong(2, e.clientId());
        statement.setLong(3, e.computerId());
        statement.setObject(4, e.start());
        statement.setObject(5, e.end());
        statement.setBigDecimal(6, e.price());
        statement.setString(7, e.status().name());
    }

    @Override
    protected Booking map(ResultSet row) throws SQLException {
        return new Booking(row.getLong("id"), row.getLong("client_id"), row.getLong("computer_id"),
                row.getObject("start_time", java.time.LocalDateTime.class),
                row.getObject("end_time", java.time.LocalDateTime.class),
                row.getBigDecimal("price"), BookingStatus.valueOf(row.getString("status")));
    }
}
