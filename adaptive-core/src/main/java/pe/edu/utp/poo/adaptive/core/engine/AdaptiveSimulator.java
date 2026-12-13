package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.api.Result;
import pe.edu.utp.poo.adaptive.api.StepRequest;
import pe.edu.utp.poo.adaptive.core.monitor.MetricsMonitor;
import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.model.Particle;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.rules.Decision;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.LongSupplier;

/**
 * @brief Ciclo adaptativo completo: Entrada &rarr; Monitor &rarr; Adaptacion &rarr; Plugin
 *        &rarr; Resultado &rarr; Registro.
 *
 * Composicion: contiene el registro de plugins, el motor de reglas, el monitor,
 * la particula y el log. Solo conoce la interfaz {@link PhysicsIntegrator}.
 */
public class AdaptiveSimulator {

    private final StrategyRegistry<PhysicsIntegrator> registry;
    private final AdaptationEngine engine;
    private final MetricsMonitor monitor;
    private final PhysicsInput input;
    private final PhysicsState initialState;
    private final String initialStrategy;
    private final ExecutionLog log;
    private final List<SimulationListener> listeners = new CopyOnWriteArrayList<>();
    private final List<AdaptationEvent> events = new ArrayList<>();

    private Particle particle;
    private PhysicsIntegrator active;
    private long step;
    private double maxEnergyError;
    private double fpsSum;
    private long fpsCount;
    private volatile boolean precisionMode;

    public AdaptiveSimulator(StrategyRegistry<PhysicsIntegrator> registry, AdaptationEngine engine,
                             MetricsMonitor monitor, PhysicsInput input, PhysicsState initialState,
                             String initialStrategy) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.engine = Objects.requireNonNull(engine, "engine");
        this.monitor = Objects.requireNonNull(monitor, "monitor");
        this.input = Objects.requireNonNull(input, "input");
        this.initialState = Objects.requireNonNull(initialState, "initialState");
        this.initialStrategy = registry.contains(initialStrategy) ? initialStrategy : engine.getDefaultStrategy();
        this.log = new ExecutionLog(5_000);
        reset();
    }

    /** Vuelve al estado inicial (misma fisica, misma estrategia inicial). */
    public final void reset() {
        particle = new Particle("particula", initialState, 400);
        active = registry.require(initialStrategy);
        step = 0;
        maxEnergyError = 0;
        events.clear();
        log.clear();
        fpsSum = 0;
        fpsCount = 0;
        monitor.reset();
        monitor.setReferenceEnergy(input.energy(initialState));
        engine.reset();
    }

    /**
     * Ejecuta un paso del ciclo adaptativo.
     *
     * @param frameNanos duracion del cuadro anterior (lo mide la GUI o lo simula el escenario)
     * @return lo ocurrido en el paso
     * @throws AdaptiveException si ni la estrategia activa ni la de respaldo pueden ejecutar
     */
    public StepSnapshot step(long frameNanos) {
        // 2. Monitor
        monitor.recordFrame(frameNanos);
        Context context = monitor.snapshot(step, precisionMode);

        // 3. Adaptacion
        Decision decision = engine.decide(context, active.id());
        if (!decision.strategyId().equals(active.id())) {
            switchTo(decision, context);
        }

        // 4. Plugin (solo por el contrato)
        Result<PhysicsState> result = active.execute(new StepRequest(particle.getState(), input));
        if (!result.success()) {
            result = recover(result, context);
        }

        // 5. Resultado
        PhysicsState next = result.value();
        particle.advanceTo(next);
        double energy = input.energy(next);
        monitor.recordEnergy(energy);
        maxEnergyError = Math.max(maxEnergyError, monitor.currentEnergyError());
        fpsSum += context.fps();
        fpsCount++;
        step++;

        // 6. Registro
        log.add(new LogEntry(step, active.id(), decision.ruleName(), decision.reason(),
                context.fps(), context.energyError(), result.elapsedNanos()));
        StepSnapshot snapshot = new StepSnapshot(step, context, decision, next, energy, result.elapsedNanos());
        listeners.forEach(l -> l.onStep(snapshot));
        return snapshot;
    }

    /**
     * Ejecuta varios pasos seguidos.
     *
     * @param steps         cantidad de pasos
     * @param frameDuration proveedor de la duracion de cada cuadro (ns)
     * @param scenarioName  nombre para el reporte
     * @return reporte final
     */
    public SimulationReport run(int steps, LongSupplier frameDuration, String scenarioName) {
        long start = System.currentTimeMillis();
        for (int i = 0; i < steps; i++) {
            step(frameDuration.getAsLong());
        }
        return report(scenarioName, System.currentTimeMillis() - start);
    }

    /**
     * Construye el reporte del estado actual (tambien lo usa la GUI al guardar).
     *
     * @param scenarioName nombre del escenario
     * @param durationMs   duracion real
     * @return reporte inmutable
     */
    public SimulationReport report(String scenarioName, long durationMs) {
        return new SimulationReport(scenarioName, (int) step, initialStrategy, active.id(), events,
                averageFps(), maxEnergyError, monitor.currentEnergyError(),
                log.usageByStrategy(), durationMs);
    }

    private void switchTo(Decision decision, Context context) {
        String from = active.id();
        active = registry.require(decision.strategyId());
        AdaptationEvent event = new AdaptationEvent(context.step(), from, active.id(),
                decision.ruleName(), decision.reason(), context.fps(), context.energyError());
        events.add(event);
        listeners.forEach(l -> l.onSwitch(event));
    }

    private Result<PhysicsState> recover(Result<PhysicsState> failed, Context context) {
        String fallbackId = engine.getDefaultStrategy();
        if (fallbackId.equals(active.id())) {
            throw new AdaptiveException("Fallo la estrategia " + failed.strategyId() + ": " + failed.message());
        }
        switchTo(new Decision(fallbackId, "respaldo", "Fallo " + failed.strategyId() + ": "
                + failed.message()), context);
        Result<PhysicsState> retry = active.execute(new StepRequest(particle.getState(), input));
        if (!retry.success()) {
            throw new AdaptiveException("Tambien fallo la estrategia de respaldo: " + retry.message());
        }
        return retry;
    }

    public void addListener(SimulationListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeListener(SimulationListener listener) {
        listeners.remove(listener);
    }

    public void setPrecisionMode(boolean precisionMode) {
        this.precisionMode = precisionMode;
    }

    public boolean isPrecisionMode() {
        return precisionMode;
    }

    public double averageFps() {
        return fpsCount == 0 ? 0.0 : fpsSum / fpsCount;
    }

    public String getActiveStrategyId() {
        return active.id();
    }

    public PhysicsIntegrator getActiveStrategy() {
        return active;
    }

    public Particle getParticle() {
        return particle;
    }

    public long getStep() {
        return step;
    }

    public double getMaxEnergyError() {
        return maxEnergyError;
    }

    public MetricsMonitor getMonitor() {
        return monitor;
    }

    public ExecutionLog getLog() {
        return log;
    }

    public List<AdaptationEvent> getEvents() {
        return List.copyOf(events);
    }

    public StrategyRegistry<PhysicsIntegrator> getRegistry() {
        return registry;
    }

    public PhysicsInput getInput() {
        return input;
    }
}
