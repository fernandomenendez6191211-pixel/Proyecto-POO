package pe.edu.utp.poo.adaptive.domain.rules;

import pe.edu.utp.poo.adaptive.domain.model.Context;

/**
 * @brief Regla 3: si el usuario activa el modo precision, usar Runge-Kutta 4 (plugin Scala).
 */
public class PrecisionModeRule extends AbstractRule {

    /** Nombre canonico usado en la configuracion JSON. */
    public static final String NAME = "modo-precision";

    public PrecisionModeRule(int priority, String targetStrategy) {
        super(NAME, priority, targetStrategy);
    }

    @Override
    public boolean matches(Context context) {
        return context.precisionMode();
    }

    @Override
    public String explain(Context context) {
        return "Modo precision activado por el usuario";
    }
}
