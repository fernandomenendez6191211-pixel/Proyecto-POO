package pe.edu.utp.poo.adaptive.domain.entity;

import java.util.List;
import java.util.Locale;

/**
 * @brief Resumen de una ejecucion de simulacion (tabla {@code simulation_run}).
 */
public class SimulationRun extends BaseEntity {

    private Integer scenarioId;
    private String scenarioName;
    private String initialStrategy;
    private String finalStrategy;
    private int steps;
    private double avgFps;
    private double maxEnergyError;
    private double finalEnergyError;
    private int switches;
    private long durationMs;

    public SimulationRun() {
        super();
    }

    @Override
    protected void collectErrors(List<String> errors) {
        if (scenarioName == null || scenarioName.isBlank()) {
            errors.add("La ejecucion debe indicar el escenario");
        }
        if (initialStrategy == null || finalStrategy == null) {
            errors.add("Faltan las estrategias inicial/final");
        }
        if (steps < 0 || switches < 0 || durationMs < 0) {
            errors.add("Pasos, cambios y duracion no pueden ser negativos");
        }
        if (avgFps < 0 || maxEnergyError < 0 || finalEnergyError < 0) {
            errors.add("Las metricas no pueden ser negativas");
        }
    }

    public Integer getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Integer scenarioId) {
        this.scenarioId = scenarioId;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public String getInitialStrategy() {
        return initialStrategy;
    }

    public void setInitialStrategy(String initialStrategy) {
        this.initialStrategy = initialStrategy;
    }

    public String getFinalStrategy() {
        return finalStrategy;
    }

    public void setFinalStrategy(String finalStrategy) {
        this.finalStrategy = finalStrategy;
    }

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public double getAvgFps() {
        return avgFps;
    }

    public void setAvgFps(double avgFps) {
        this.avgFps = avgFps;
    }

    public double getMaxEnergyError() {
        return maxEnergyError;
    }

    public void setMaxEnergyError(double maxEnergyError) {
        this.maxEnergyError = maxEnergyError;
    }

    public double getFinalEnergyError() {
        return finalEnergyError;
    }

    public void setFinalEnergyError(double finalEnergyError) {
        this.finalEnergyError = finalEnergyError;
    }

    public int getSwitches() {
        return switches;
    }

    public void setSwitches(int switches) {
        this.switches = switches;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "Run #%s %s: %s -> %s, %d cambios, FPS %.1f, error max %.2f %%",
                getId(), scenarioName, initialStrategy, finalStrategy, switches, avgFps, maxEnergyError * 100);
    }
}
