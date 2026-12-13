package pe.edu.utp.poo.adaptive.core.monitor;

/**
 * @brief Base comun de las metricas: nombre y unidad.
 */
public abstract class AbstractMetric implements Metric {

    private final String name;
    private final String unit;

    protected AbstractMetric(String name, String unit) {
        this.name = name;
        this.unit = unit;
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final String unit() {
        return unit;
    }

    @Override
    public String toString() {
        return display();
    }
}
