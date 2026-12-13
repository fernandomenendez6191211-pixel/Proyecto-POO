package pe.edu.utp.poo.adaptive.core.monitor;

import pe.edu.utp.poo.adaptive.domain.model.Context;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @brief Monitor: compone las dos metricas y entrega un {@link Context} a las reglas.
 */
public class MetricsMonitor {

    private final FpsMetric fps;
    private final EnergyErrorMetric energyError;

    /** @param fpsWindow ventana del promedio movil de FPS */
    public MetricsMonitor(int fpsWindow) {
        this.fps = new FpsMetric(fpsWindow);
        this.energyError = new EnergyErrorMetric();
    }

    public void recordFrame(long frameNanos) {
        fps.recordFrame(frameNanos);
    }

    public void setReferenceEnergy(double energy) {
        energyError.setReference(energy);
    }

    public void recordEnergy(double energy) {
        energyError.record(energy);
    }

    /**
     * Construye la foto de metricas para el paso actual.
     *
     * @param step          paso
     * @param precisionMode modo precision pedido por el usuario
     * @return contexto inmutable
     */
    public Context snapshot(long step, boolean precisionMode) {
        return new Context(step, fps.value(), energyError.value(), precisionMode);
    }

    /** @return todas las metricas (polimorfismo sobre {@link Metric}) */
    public List<Metric> metrics() {
        return List.of(fps, energyError);
    }

    /** @return nombre -&gt; valor, en orden de declaracion (stream + collector) */
    public Map<String, Double> asMap() {
        return metrics().stream()
                .collect(Collectors.toMap(Metric::name, Metric::value, (a, b) -> a, LinkedHashMap::new));
    }

    public double currentFps() {
        return fps.value();
    }

    public double currentEnergyError() {
        return energyError.value();
    }

    /** Reinicia ambas metricas. */
    public void reset() {
        metrics().forEach(Metric::reset);
    }
}
