package pe.edu.utp.poo.adaptive.core.monitor;

/**
 * @brief Metrica observable por el Monitor (polimorfismo: FPS y error de energia).
 */
public interface Metric {

    /** @return nombre de la metrica */
    String name();

    /** @return unidad de medida */
    String unit();

    /** @return valor actual */
    double value();

    /** Reinicia la metrica. */
    void reset();

    /** @return valor formateado con su unidad */
    default String display() {
        return String.format(java.util.Locale.ROOT, "%s = %.2f %s", name(), value(), unit());
    }
}
