package pe.edu.utp.poo.adaptive.domain.rules;

import java.util.Objects;

/**
 * @brief Clase abstracta con el estado comun de todas las reglas.
 *
 * Las subclases solo implementan {@code matches} y {@code explain}
 * (herencia util: evita repetir nombre, prioridad y destino).
 */
public abstract class AbstractRule implements AdaptationRule {

    private final String name;
    private final int priority;
    private final String targetStrategy;

    protected AbstractRule(String name, int priority, String targetStrategy) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("La regla necesita nombre");
        }
        this.name = name;
        this.priority = priority;
        this.targetStrategy = Objects.requireNonNull(targetStrategy, "targetStrategy");
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final int priority() {
        return priority;
    }

    @Override
    public final String targetStrategy() {
        return targetStrategy;
    }

    @Override
    public String toString() {
        return name + " [prioridad " + priority + " -> " + targetStrategy + "]";
    }
}
