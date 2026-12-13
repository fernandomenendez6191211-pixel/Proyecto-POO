package pe.edu.utp.poo.adaptive.core.reflect;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * @brief Construye instancias de plugins con Reflection
 *        ({@code getDeclaredConstructor().newInstance()}).
 */
public class PluginFactory {

    private final PluginValidator validator;

    public PluginFactory(PluginValidator validator) {
        this.validator = validator;
    }

    /**
     * Valida y crea una instancia tipada.
     *
     * @param type     clase del plugin
     * @param contract interfaz esperada
     * @param <T>      tipo del contrato
     * @return instancia nueva
     * @throws PluginLoadException si la clase no es valida o el constructor falla
     */
    public <T> T create(Class<?> type, Class<T> contract) {
        List<String> problems = validator.problems(type, contract);
        if (!problems.isEmpty()) {
            throw new PluginLoadException(type.getName() + " rechazada: " + String.join(", ", problems));
        }
        try {
            Object instance = type.getDeclaredConstructor().newInstance();
            return contract.cast(instance);
        } catch (InvocationTargetException ex) {
            throw new PluginLoadException("El constructor de " + type.getName() + " lanzo "
                    + ex.getTargetException(), ex.getTargetException());
        } catch (ReflectiveOperationException ex) {
            throw new PluginLoadException("No se pudo instanciar " + type.getName(), ex);
        }
    }
}
