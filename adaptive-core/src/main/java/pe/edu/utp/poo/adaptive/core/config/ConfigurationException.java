package pe.edu.utp.poo.adaptive.core.config;

import pe.edu.utp.poo.adaptive.domain.AdaptiveException;

/**
 * @brief Error al leer, validar o guardar la configuracion JSON.
 */
public class ConfigurationException extends AdaptiveException {

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
