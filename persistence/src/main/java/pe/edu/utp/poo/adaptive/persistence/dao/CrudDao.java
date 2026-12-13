package pe.edu.utp.poo.adaptive.persistence.dao;

import java.util.List;
import java.util.Optional;

/**
 * @brief Contrato generico CRUD (Create, Read, Update, Delete).
 *
 * @tparam T  tipo de entidad
 * @tparam ID tipo del identificador
 */
public interface CrudDao<T, ID> {

    /** Inserta y devuelve la entidad con su id generado. */
    T create(T entity);

    /** Busca por id. */
    Optional<T> findById(ID id);

    /** Lista todas las filas ordenadas por id. */
    List<T> findAll();

    /** Actualiza; devuelve false si el id no existe. */
    boolean update(T entity);

    /** Elimina; devuelve false si el id no existe. */
    boolean delete(ID id);

    /** Cuenta filas. */
    long count();
}
