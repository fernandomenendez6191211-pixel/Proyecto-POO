package pe.edu.utp.poo.adaptive.domain.entity;

import java.util.List;
import java.util.Locale;

/**
 * @brief Registro de un cambio de componente: que se uso, desde cuando y por que
 *        (tabla {@code adaptation_event}).
 */
public class AdaptationEvent extends BaseEntity {

    private Integer runId;
    private long step;
    private String fromStrategy;
    private String toStrategy;
    private String ruleName;
    private String reason;
    private double fps;
    private double energyError;

    public AdaptationEvent() {
        super();
    }

    /** Constructor de conveniencia para eventos aun no persistidos. */
    public AdaptationEvent(long step, String fromStrategy, String toStrategy, String ruleName,
                           String reason, double fps, double energyError) {
        this();
        this.step = step;
        this.fromStrategy = fromStrategy;
        this.toStrategy = toStrategy;
        this.ruleName = ruleName;
        this.reason = reason;
        this.fps = fps;
        this.energyError = energyError;
    }

    @Override
    protected void collectErrors(List<String> errors) {
        if (toStrategy == null || toStrategy.isBlank()) {
            errors.add("El evento debe indicar la estrategia destino");
        }
        if (ruleName == null || ruleName.isBlank()) {
            errors.add("El evento debe indicar la regla");
        }
        if (step < 0) {
            errors.add("El paso no puede ser negativo");
        }
    }

    public Integer getRunId() {
        return runId;
    }

    public void setRunId(Integer runId) {
        this.runId = runId;
    }

    public long getStep() {
        return step;
    }

    public void setStep(long step) {
        this.step = step;
    }

    public String getFromStrategy() {
        return fromStrategy;
    }

    public void setFromStrategy(String fromStrategy) {
        this.fromStrategy = fromStrategy;
    }

    public String getToStrategy() {
        return toStrategy;
    }

    public void setToStrategy(String toStrategy) {
        this.toStrategy = toStrategy;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getFps() {
        return fps;
    }

    public void setFps(double fps) {
        this.fps = fps;
    }

    public double getEnergyError() {
        return energyError;
    }

    public void setEnergyError(double energyError) {
        this.energyError = energyError;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "paso %d: %s -> %s (%s) FPS=%.1f error=%.2f%%",
                step, fromStrategy == null ? "-" : fromStrategy, toStrategy, reason, fps, energyError * 100);
    }
}
