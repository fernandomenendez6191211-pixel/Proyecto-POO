package pe.edu.utp.poo.adaptive.domain;

/**
 * @brief Excepcion base (no verificada) de todo el sistema adaptativo.
 *
 * Jerarquia: {@code AdaptiveException} &rarr; {@code ValidationException},
 * {@code PluginLoadException}, {@code ConfigurationException}, {@code PersistenceException}.
 */
public class AdaptiveException extends RuntimeException {

    public AdaptiveException(String message) {
        super(message);
    }

    public AdaptiveException(String message, Throwable cause) {
        super(message, cause);
    }
}
