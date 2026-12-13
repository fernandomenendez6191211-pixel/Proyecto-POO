package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * @brief Resumen inmutable de una simulacion terminada.
 *
 * @param scenarioName     escenario
 * @param steps            pasos ejecutados
 * @param initialStrategy  estrategia inicial
 * @param finalStrategy    estrategia final
 * @param events           cambios de componente
 * @param avgFps           FPS promedio
 * @param maxEnergyError   error maximo de energia
 * @param finalEnergyError error final de energia
 * @param usage            pasos por estrategia
 * @param durationMs       duracion real de la corrida
 */
public record SimulationReport(String scenarioName, int steps, String initialStrategy, String finalStrategy,
                               List<AdaptationEvent> events, double avgFps, double maxEnergyError,
                               double finalEnergyError, Map<String, Long> usage, long durationMs) {

    public SimulationReport {
        events = List.copyOf(events);
        usage = Map.copyOf(usage);
    }

    /** @return true si hubo al menos un cambio automatico de componente */
    public boolean switched() {
        return events.stream().anyMatch(e -> e.getFromStrategy() != null
                && !e.getFromStrategy().equals(e.getToStrategy()));
    }

    /** Convierte el reporte en la entidad persistente. */
    public SimulationRun toEntity(Integer scenarioId) {
        SimulationRun run = new SimulationRun();
        run.setScenarioId(scenarioId);
        run.setScenarioName(scenarioName);
        run.setInitialStrategy(initialStrategy);
        run.setFinalStrategy(finalStrategy);
        run.setSteps(steps);
        run.setAvgFps(avgFps);
        run.setMaxEnergyError(maxEnergyError);
        run.setFinalEnergyError(finalEnergyError);
        run.setSwitches((int) events.stream().filter(e -> e.getFromStrategy() != null).count());
        run.setDurationMs(durationMs);
        return run;
    }

    /** @return resumen de una linea */
    public String summary() {
        return String.format(Locale.ROOT,
                "%-18s %5d pasos | %-6s -> %-6s | cambios %d | FPS %6.1f | error max %6.2f %% | final %6.3f %%",
                scenarioName, steps, initialStrategy, finalStrategy, events.size(), avgFps,
                maxEnergyError * 100, finalEnergyError * 100);
    }
}
