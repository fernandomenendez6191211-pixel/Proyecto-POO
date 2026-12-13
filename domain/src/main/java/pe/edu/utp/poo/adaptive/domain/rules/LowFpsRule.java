package pe.edu.utp.poo.adaptive.domain.rules;

import pe.edu.utp.poo.adaptive.domain.model.Context;

import java.util.Locale;

/**
 * @brief Regla 1: si los FPS caen bajo el umbral, usar el integrador mas barato (Euler).
 */
public class LowFpsRule extends AbstractRule {

    /** Nombre canonico usado en la configuracion JSON. */
    public static final String NAME = "fps-bajos";

    private final double minFps;

    public LowFpsRule(double minFps, int priority, String targetStrategy) {
        super(NAME, priority, targetStrategy);
        if (minFps <= 0) {
            throw new IllegalArgumentException("minFps debe ser > 0");
        }
        this.minFps = minFps;
    }

    public double getMinFps() {
        return minFps;
    }

    @Override
    public boolean matches(Context context) {
        return context.fps() < minFps;
    }

    @Override
    public String explain(Context context) {
        return String.format(Locale.ROOT, "FPS %.1f < %.0f: se prioriza rendimiento", context.fps(), minFps);
    }
}
