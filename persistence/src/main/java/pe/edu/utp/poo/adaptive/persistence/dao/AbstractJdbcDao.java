package pe.edu.utp.poo.adaptive.persistence.dao;

import pe.edu.utp.poo.adaptive.domain.entity.BaseEntity;
import pe.edu.utp.poo.adaptive.persistence.ConnectionProvider;
import pe.edu.utp.poo.adaptive.persistence.PersistenceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @brief DAO JDBC generico (Template Method): implementa todo el CRUD una sola vez.
 *
 * Cada subclase solo declara tabla, columnas, como enlazar parametros
 * ({@link #bind}) y como leer una fila ({@link #map}). Todas las consultas usan
 * {@link PreparedStatement} (evita inyeccion SQL).
 *
 * @tparam T entidad que hereda de {@link BaseEntity}
 */
public abstract class AbstractJdbcDao<T extends BaseEntity> implements CrudDao<T, Integer> {

    protected final ConnectionProvider provider;

    protected AbstractJdbcDao(ConnectionProvider provider) {
        this.provider = Objects.requireNonNull(provider, "provider");
    }

    /** @return nombre de la tabla */
    protected abstract String table();

    /** @return columnas (sin id) en el orden en que {@link #bind} enlaza los parametros */
    protected abstract List<String> columns();

    /** Enlaza los valores de la entidad desde el parametro 1. */
    protected abstract void bind(PreparedStatement ps, T entity) throws SQLException;

    /** Convierte la fila actual en entidad. */
    protected abstract T map(ResultSet rs) throws SQLException;

    // ------------------------------------------------------------------ CRUD

    @Override
    public T create(T entity) {
        try (Connection c = provider.getConnection()) {
            return create(c, entity);
        } catch (SQLException ex) {
            throw wrap("insertar en " + table(), ex);
        }
    }

    /** Inserta usando una conexion existente (para transacciones). */
    public T create(Connection c, T entity) throws SQLException {
        Objects.requireNonNull(entity, "entity");
        if (!entity.isNew()) {
            throw new PersistenceException("La entidad ya tiene id " + entity.getId());
        }
        entity.validate();
        String sql = "INSERT INTO " + table() + " (" + String.join(", ", columns()) + ") VALUES ("
                + String.join(", ", Collections.nCopies(columns().size(), "?")) + ")";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, entity);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getInt(1));
                }
            }
        }
        return entity;
    }

    @Override
    public Optional<T> findById(Integer id) {
        List<T> rows = query("SELECT * FROM " + table() + " WHERE id = ?", ps -> ps.setInt(1, id));
        return rows.stream().findFirst();
    }

    @Override
    public List<T> findAll() {
        return query("SELECT * FROM " + table() + " ORDER BY id", ps -> { });
    }

    @Override
    public boolean update(T entity) {
        Objects.requireNonNull(entity, "entity");
        if (entity.isNew()) {
            throw new PersistenceException("No se puede actualizar una entidad sin id");
        }
        entity.validate();
        String sets = String.join(", ", columns().stream().map(col -> col + " = ?").toList());
        String sql = "UPDATE " + table() + " SET " + sets + " WHERE id = ?";
        try (Connection c = provider.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, entity);
            ps.setInt(columns().size() + 1, entity.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrap("actualizar " + table(), ex);
        }
    }

    @Override
    public boolean delete(Integer id) {
        return execute("DELETE FROM " + table() + " WHERE id = ?", ps -> ps.setInt(1, id)) == 1;
    }

    @Override
    public long count() {
        try (Connection c = provider.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM " + table());
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException ex) {
            throw wrap("contar " + table(), ex);
        }
    }

    // ------------------------------------------------------------- utilidades

    /** Ejecuta una consulta con parametros enlazados por una lambda. */
    protected List<T> query(String sql, SqlConsumer<PreparedStatement> binder) {
        try (Connection c = provider.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.accept(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        } catch (SQLException ex) {
            throw wrap("consultar " + table(), ex);
        }
    }

    /** Ejecuta un INSERT/UPDATE/DELETE y devuelve las filas afectadas. */
    protected int execute(String sql, SqlConsumer<PreparedStatement> binder) {
        try (Connection c = provider.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.accept(ps);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw wrap("modificar " + table(), ex);
        }
    }

    /** Lee id y created_at, comunes a todas las tablas. */
    protected void mapBase(ResultSet rs, T entity) throws SQLException {
        entity.setId(rs.getInt("id"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            entity.setCreatedAt(created.toLocalDateTime());
        }
    }

    /** Convierte la fecha de creacion para JDBC. */
    protected static Timestamp timestamp(LocalDateTime time) {
        return Timestamp.valueOf(time == null ? LocalDateTime.now().withNano(0) : time);
    }

    /** Enlaza un Integer que puede ser null. */
    protected static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, java.sql.Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private PersistenceException wrap(String action, SQLException ex) {
        return new PersistenceException("Error al " + action + ": " + ex.getMessage(), ex);
    }
}
