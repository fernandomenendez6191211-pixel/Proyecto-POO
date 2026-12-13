package pe.edu.utp.poo.adaptive.core.reflect;

import pe.edu.utp.poo.adaptive.domain.AdaptiveException;

/**
 * @brief Error al descubrir, validar o instanciar un plugin por Reflection.
 */
public class PluginLoadException extends AdaptiveException {

    public PluginLoadException(String message) {
        super(message);
    }

    public PluginLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
