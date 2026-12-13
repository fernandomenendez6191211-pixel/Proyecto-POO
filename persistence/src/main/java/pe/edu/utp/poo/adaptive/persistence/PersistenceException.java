package pe.edu.utp.poo.adaptive.persistence;

import pe.edu.utp.poo.adaptive.domain.AdaptiveException;

/**
 * @brief Envuelve los {@code SQLException} (verificados) en una excepcion del dominio.
 */
public class PersistenceException extends AdaptiveException {

    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
