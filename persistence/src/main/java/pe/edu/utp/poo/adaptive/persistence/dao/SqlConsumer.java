package pe.edu.utp.poo.adaptive.persistence.dao;

import java.sql.SQLException;

/**
 * @brief Consumidor que puede lanzar {@link SQLException} (para lambdas JDBC).
 *
 * @tparam T tipo consumido
 */
@FunctionalInterface
public interface SqlConsumer<T> {

    void accept(T value) throws SQLException;
}
