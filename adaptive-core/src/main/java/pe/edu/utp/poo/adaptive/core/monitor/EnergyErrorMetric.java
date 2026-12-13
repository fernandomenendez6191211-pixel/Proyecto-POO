package pe.edu.utp.poo.adaptive.core.monitor;

/**
 * @brief Metrica 2: error relativo de conservacion de energia |E - E0| / |E0|.
 */
public class EnergyErrorMetric extends AbstractMetric {

    private double reference = Double.NaN;
    private double current = Double.NaN;

    public EnergyErrorMetric() {
        super("Error de energia", "fraccion");
    }

    /** Fija la energia inicial E0 (referencia). */
    public void setReference(double energy) {
        if (!Double.isFinite(energy) || energy == 0) {
            throw new IllegalArgumentException("La energia de referencia debe ser finita y distinta de 0");
        }
        this.reference = energy;
        this.current = energy;
    }

    /** Registra la energia del estado actual. */
    public void record(double energy) {
        this.current = energy;
    }

    /** @return error relativo; 0 si no hay referencia */
    @Override
    public double value() {
        if (Double.isNaN(reference) || Double.isNaN(current)) {
            return 0.0;
        }
        double error = Math.abs(current - reference) / Math.abs(reference);
        return Double.isFinite(error) ? error : Double.MAX_VALUE;
    }

    @Override
    public void reset() {
        current = reference;
    }

    public double getReference() {
        return reference;
    }
}
