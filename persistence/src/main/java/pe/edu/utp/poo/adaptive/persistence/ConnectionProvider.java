package pe.edu.utp.poo.adaptive.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @brief Fuente de conexiones JDBC (interfaz funcional: se puede pasar una lambda).
 */
@FunctionalInterface
public interface ConnectionProvider {

    /**
     * @return conexion nueva; quien la pide debe cerrarla (try-with-resources)
     * @throws SQLException si no se puede conectar
     */
    Connection getConnection() throws SQLException;

    /** Crea un proveedor basado en {@link DriverManager}. */
    static ConnectionProvider of(DatabaseConfig config) {
        return () -> DriverManager.getConnection(config.url(), config.user(), config.password());
    }
}
