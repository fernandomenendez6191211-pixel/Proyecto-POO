package pe.edu.utp.poo.adaptive.domain.rules;

import pe.edu.utp.poo.adaptive.domain.model.Context;

import java.util.Locale;

/**
 * @brief Regla 2: si el error de energia supera el maximo, usar un integrador estable (Verlet).
 */
public class EnergyErrorRule extends AbstractRule {

    /** Nombre canonico usado en la configuracion JSON. */
    public static final String NAME = "error-energia";

    private final double maxError;

    public EnergyErrorRule(double maxError, int priority, String targetStrategy) {
        super(NAME, priority, targetStrategy);
        if (maxError <= 0 || maxError >= 1) {
            throw new IllegalArgumentException("maxError debe estar en (0, 1)");
        }
        this.maxError = maxError;
    }

    public double getMaxError() {
        return maxError;
    }

    @Override
    public boolean matches(Context context) {
        return context.energyError() > maxError;
    }

    @Override
    public String explain(Context context) {
        return String.format(Locale.ROOT, "Error de energia %.3f %% > %.1f %%: se busca estabilidad",
                context.energyErrorPercent(), maxError * 100);
    }
}
