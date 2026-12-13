package pe.edu.utp.poo.adaptive.core;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.engine.AdaptationEngine;
import pe.edu.utp.poo.adaptive.core.engine.AdaptiveSimulator;
import pe.edu.utp.poo.adaptive.core.engine.RuleFactory;
import pe.edu.utp.poo.adaptive.core.engine.SimulationListener;
import pe.edu.utp.poo.adaptive.core.engine.SimulationReport;
import pe.edu.utp.poo.adaptive.core.engine.StrategyRegistry;
import pe.edu.utp.poo.adaptive.core.fixtures.FailingIntegrator;
import pe.edu.utp.poo.adaptive.core.monitor.MetricsMonitor;
import pe.edu.utp.poo.adaptive.core.scenario.DefaultScenarios;
import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;
import pe.edu.utp.poo.adaptive.domain.rules.EnergyErrorRule;
import pe.edu.utp.poo.adaptive.domain.rules.LowFpsRule;
import pe.edu.utp.poo.adaptive.domain.rules.PrecisionModeRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Los tres escenarios obligatorios + el escenario de control, de punta a punta
 * (configuracion JSON -&gt; Reflection -&gt; monitor -&gt; reglas -&gt; plugin -&gt; reporte).
 */
@DisplayName("Escenarios y cambio automatico de componente")
class ScenarioTest {

    private static AdaptiveSystem system;

    @BeforeAll
    static void boot() {
        system = AdaptiveSystem.bootstrap((java.nio.file.Path) null);
    }

    private static Scenario scenario(String name) {
        return DefaultScenarios.all().stream().filter(s -> s.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void scenario1LowFpsSwitchesToEuler() {
        SimulationReport r = system.newScenarioRunner().run(scenario(DefaultScenarios.LOW_FPS));
        assertEquals("verlet", r.initialStrategy());
        assertEquals("euler", r.finalStrategy());
        assertTrue(r.switched());
        AdaptationEvent e = r.events().get(0);
        assertEquals(LowFpsRule.NAME, e.getRuleName());
        assertTrue(e.getFps() < 30);
        assertTrue(r.avgFps() < 30);
    }

    @Test
    void scenario2EnergyErrorSwitchesToVerlet() {
        SimulationReport r = system.newScenarioRunner().run(scenario(DefaultScenarios.ENERGY_ERROR));
        assertEquals("euler", r.initialStrategy());
        assertEquals("verlet", r.finalStrategy());
        AdaptationEvent e = r.events().get(0);
        assertEquals(EnergyErrorRule.NAME, e.getRuleName());
        assertTrue(e.getEnergyError() > 0.05);
        assertTrue(e.getStep() > 100 && e.getStep() < 140, "el cambio ocurre cerca del paso 122: " + e.getStep());
        // despues del cambio Verlet ya no deja crecer el error
        assertTrue(r.maxEnergyError() < 0.051, "error max " + r.maxEnergyError());
        assertTrue(r.usage().get("verlet") > r.usage().get("euler"));
    }

    @Test
    void scenario3PrecisionLoadsScalaPlugin() {
        SimulationReport r = system.newScenarioRunner().run(scenario(DefaultScenarios.PRECISION));
        assertEquals("rk4", r.finalStrategy());
        assertEquals(PrecisionModeRule.NAME, r.events().get(0).getRuleName());
        assertEquals(Map.of("rk4", 600L), r.usage());
        assertTrue(r.maxEnergyError() < 1e-6, "RK4 casi no tiene error: " + r.maxEnergyError());
        String className = system.getRegistry().require("rk4").getClass().getName();
        assertTrue(className.contains("scalaimpl"), "el plugin activo es la clase Scala: " + className);
    }

    @Test
    void normalScenarioKeepsEuler() {
        SimulationReport r = system.newScenarioRunner().run(scenario(DefaultScenarios.NORMAL));
        assertFalse(r.switched());
        assertEquals("euler", r.finalStrategy());
        assertTrue(r.summary().contains("Normal"));
        SimulationRun run = r.toEntity(9);
        assertEquals(9, run.getScenarioId());
        assertEquals(0, run.getSwitches());
        assertEquals(3, DefaultScenarios.required().size());
    }

    @Test
    void liveToggleOfPrecisionModeSwitchesAtRuntime() {
        AdaptiveSimulator sim = system.getSimulatorFactory().create(scenario(DefaultScenarios.NORMAL));
        List<AdaptationEvent> events = new ArrayList<>();
        sim.addListener(SimulationListener.switches(events::add));
        sim.step(16_000_000);
        assertEquals("euler", sim.getActiveStrategyId());
        sim.setPrecisionMode(true);
        sim.step(16_000_000);
        assertEquals("rk4", sim.getActiveStrategyId());
        assertEquals(1, events.size());
        assertTrue(sim.isPrecisionMode());
        assertEquals(2, sim.getStep());
        sim.reset();
        assertEquals(0, sim.getStep());
        assertEquals("euler", sim.getActiveStrategyId());
    }

    @Test
    void failingPluginFallsBackToDefault() {
        StrategyRegistry<PhysicsIntegrator> registry = new StrategyRegistry<>();
        system.getRegistry().all().forEach(registry::register);
        registry.register(new FailingIntegrator("roto"));
        AdaptationEngine engine = new AdaptationEngine(List.of(), registry, "euler", 0);
        AdaptiveSimulator sim = new AdaptiveSimulator(registry, engine, new MetricsMonitor(5),
                PhysicsInput.spring(1, 4, 0.01), PhysicsState.initial(new Vector2D(1, 0), new Vector2D(0, 2)), "roto");
        sim.step(16_000_000);
        assertEquals("euler", sim.getActiveStrategyId());
        assertEquals("respaldo", sim.getEvents().get(0).getRuleName());

        StrategyRegistry<PhysicsIntegrator> onlyBroken = new StrategyRegistry<>();
        onlyBroken.register(new FailingIntegrator("roto"));
        AdaptiveSimulator doomed = new AdaptiveSimulator(onlyBroken,
                new AdaptationEngine(List.of(), onlyBroken, "roto", 0), new MetricsMonitor(5),
                PhysicsInput.spring(1, 4, 0.01), PhysicsState.initial(new Vector2D(1, 0), new Vector2D(0, 2)), "roto");
        assertThrows(AdaptiveException.class, () -> doomed.step(16_000_000));
    }

    @Test
    void configChangesBehaviourWithoutTouchingCode() {
        AdaptiveConfig config = new ConfigLoader().loadDefault();
        config.rule(EnergyErrorRule.NAME).orElseThrow().setThreshold(0.01);   // umbral 1 %
        AdaptiveSystem strict = AdaptiveSystem.bootstrap(config);
        SimulationReport r = strict.newScenarioRunner().run(scenario(DefaultScenarios.NORMAL));
        assertEquals("verlet", r.finalStrategy(), "con umbral 1 % hasta el escenario normal cambia");
        assertEquals(3, strict.getDescriptors().size());
        assertEquals(3, RuleFactory.fromConfig(config.getRules()).size());
    }
}
