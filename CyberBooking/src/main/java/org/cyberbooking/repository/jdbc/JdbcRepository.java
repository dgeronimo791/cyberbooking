package org.cyberbooking.repository.jdbc;

import org.cyberbooking.config.DatabaseConfig;
import org.cyberbooking.exception.DataAccessException;
import org.cyberbooking.repository.Repository;
import java.sql.*;
import java.util.*;

public abstract class JdbcRepository<T> implements Repository<T> {
    private final DatabaseConfig database;
    private final String table;
    private final String saveSql;

    protected JdbcRepository(DatabaseConfig database, String table, String saveSql) {
        this.database = database;
        this.table = table; // Только фиксированные имена из подклассов, не ввод пользователя.
        this.saveSql = saveSql;
    }

    protected abstract void bind(PreparedStatement statement, T entity) throws SQLException;
    protected abstract T map(ResultSet row) throws SQLException;

    private DataAccessException failure(String operation, SQLException e) {
        return new DataAccessException(operation + " (" + table + ", SQLState: " + e.getSQLState() + ")", e);
    }

    @Override
    public long nextId() {
        String sql = "SELECT nextval(pg_get_serial_sequence(?, 'id'))";
        try (Connection c = database.openConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, table);
            try (ResultSet rs = s.executeQuery()) {
                if (!rs.next()) throw new SQLException("Не удалось получить ID");
                return rs.getLong(1);
            }
        } catch (SQLException e) { throw failure("Ошибка получения ID", e); }
    }

    @Override
    public T save(T entity) {
        try (Connection c = database.openConnection(); PreparedStatement s = c.prepareStatement(saveSql)) {
            bind(s, entity);
            s.executeUpdate();
            return entity;
        } catch (SQLException e) { throw failure("Ошибка сохранения", e); }
    }

    @Override
    public Optional<T> findById(long id) {
        try (Connection c = database.openConnection();
             PreparedStatement s = c.prepareStatement("SELECT * FROM " + table + " WHERE id = ?")) {
            s.setLong(1, id);
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw failure("Ошибка поиска", e); }
    }

    @Override
    public List<T> findAll() {
        try (Connection c = database.openConnection();
             PreparedStatement s = c.prepareStatement("SELECT * FROM " + table + " ORDER BY id");
             ResultSet rs = s.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rs.next()) result.add(map(rs));
            return result;
        } catch (SQLException e) { throw failure("Ошибка чтения", e); }
    }

    @Override
    public void deleteById(long id) {
        try (Connection c = database.openConnection();
             PreparedStatement s = c.prepareStatement("DELETE FROM " + table + " WHERE id = ?")) {
            s.setLong(1, id);
            s.executeUpdate();
        } catch (SQLException e) { throw failure("Ошибка удаления", e); }
    }
}
