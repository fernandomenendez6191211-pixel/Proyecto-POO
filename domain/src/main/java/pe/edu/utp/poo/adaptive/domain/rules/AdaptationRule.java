package pe.edu.utp.poo.adaptive.domain.rules;

import pe.edu.utp.poo.adaptive.domain.model.Context;

import java.util.Optional;

/**
 * @brief Regla de adaptacion: si se cumple una condicion sobre el {@link Context},
 *        recomienda un componente (id de estrategia).
 *
 * Las reglas se evaluan por prioridad descendente; la primera que aplica decide.
 */
public interface AdaptationRule extends Comparable<AdaptationRule> {

    /** @return nombre legible de la regla */
    String name();

    /** @return prioridad: mayor numero se evalua primero */
    int priority();

    /** @return id de la estrategia que recomienda esta regla */
    String targetStrategy();

    /** @return true si la condicion se cumple para el contexto */
    boolean matches(Context context);

    /** @return explicacion del motivo (para el registro) */
    String explain(Context context);

    /**
     * Metodo por defecto (template): evalua y, si aplica, construye la decision.
     *
     * @param context metricas actuales
     * @return decision si la regla aplica
     */
    default Optional<Decision> evaluate(Context context) {
        return matches(context)
                ? Optional.of(new Decision(targetStrategy(), name(), explain(context)))
                : Optional.empty();
    }

    /** Orden natural: prioridad descendente. */
    @Override
    default int compareTo(AdaptationRule other) {
        return Integer.compare(other.priority(), priority());
    }
}
