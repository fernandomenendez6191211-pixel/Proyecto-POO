package pe.edu.utp.poo.adaptive.core.scenario;

import pe.edu.utp.poo.adaptive.core.engine.AdaptiveSimulator;
import pe.edu.utp.poo.adaptive.core.engine.SimulationListener;
import pe.edu.utp.poo.adaptive.core.engine.SimulationReport;
import pe.edu.utp.poo.adaptive.core.engine.SimulatorFactory;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @brief Ejecuta escenarios sin interfaz grafica (consola y pruebas).
 *
 * La duracion de cada cuadro = costo de render del escenario + tiempo real que
 * tardo el integrador en el paso anterior. Asi los FPS son reproducibles.
 */
public class ScenarioRunner {

    private final SimulatorFactory factory;

    public ScenarioRunner(SimulatorFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory");
    }

    /**
     * @param scenario  escenario a correr
     * @param listeners observadores opcionales
     * @return reporte de la corrida
     */
    public SimulationReport run(Scenario scenario, SimulationListener... listeners) {
        AdaptiveSimulator simulator = factory.create(scenario);
        Arrays.stream(listeners).forEach(simulator::addListener);
        long renderNanos = Math.max(1L, Math.round(scenario.getRenderCostMs() * 1_000_000));
        long[] lastCompute = {0L};
        simulator.addListener(SimulationListener.steps(s -> lastCompute[0] = s.elapsedNanos()));
        return simulator.run(scenario.getSteps(), () -> renderNanos + lastCompute[0], scenario.getName());
    }

    /** Ejecuta varios escenarios y devuelve sus reportes en el mismo orden. */
    public List<SimulationReport> runAll(List<Scenario> scenarios) {
        return scenarios.stream().map(s -> run(s)).toList();
    }
}
