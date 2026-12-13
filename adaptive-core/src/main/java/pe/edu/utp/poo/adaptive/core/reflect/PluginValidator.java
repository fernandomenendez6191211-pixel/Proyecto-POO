package pe.edu.utp.poo.adaptive.core.reflect;

import pe.edu.utp.poo.adaptive.api.StrategyInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Valida con Reflection que una clase pueda usarse como plugin.
 *
 * Reglas: implementa el contrato, es una clase publica concreta, tiene
 * constructor publico sin argumentos y esta anotada con {@link StrategyInfo}.
 */
public class PluginValidator {

    /**
     * @param type     clase candidata
     * @param contract interfaz que debe implementar
     * @return lista de problemas (vacia si es valida)
     */
    public List<String> problems(Class<?> type, Class<?> contract) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(contract, "contract");
        List<String> problems = new ArrayList<>();
        int modifiers = type.getModifiers();
        if (!contract.isAssignableFrom(type)) {
            problems.add("no implementa " + contract.getSimpleName());
        }
        if (type.isInterface() || Modifier.isAbstract(modifiers)) {
            problems.add("es abstracta o interfaz");
        }
        if (!Modifier.isPublic(modifiers)) {
            problems.add("no es publica");
        }
        if (!type.isAnnotationPresent(StrategyInfo.class)) {
            problems.add("falta la anotacion @StrategyInfo");
        }
        if (!hasPublicNoArgConstructor(type)) {
            problems.add("no tiene constructor publico sin argumentos");
        }
        return problems;
    }

    /** @return true si la clase pasa todas las reglas */
    public boolean isValid(Class<?> type, Class<?> contract) {
        return problems(type, contract).isEmpty();
    }

    private static boolean hasPublicNoArgConstructor(Class<?> type) {
        for (Constructor<?> c : type.getConstructors()) {
            if (c.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }
}
