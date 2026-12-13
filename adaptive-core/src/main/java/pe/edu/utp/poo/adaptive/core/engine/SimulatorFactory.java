package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.monitor.MetricsMonitor;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;

import java.util.Objects;

/**
 * @brief Crea simuladores listos para usar a partir de la configuracion y los plugins cargados.
 */
public class SimulatorFactory {

    private final AdaptiveConfig config;
    private final StrategyRegistry<PhysicsIntegrator> registry;

    public SimulatorFactory(AdaptiveConfig config, StrategyRegistry<PhysicsIntegrator> registry) {
        this.config = Objects.requireNonNull(config, "config");
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    /** Crea un motor de reglas nuevo (cada simulacion tiene su propio enfriamiento). */
    public AdaptationEngine newEngine() {
        return new AdaptationEngine(RuleFactory.fromConfig(config.getRules()), registry,
                config.getDefaultStrategy(), config.getCooldownSteps());
    }

    /**
     * @param scenario escenario validado
     * @return simulador configurado con la fisica y estrategia inicial del escenario
     */
    public AdaptiveSimulator create(Scenario scenario) {
        scenario.validate();
        AdaptiveSimulator simulator = new AdaptiveSimulator(registry, newEngine(),
                new MetricsMonitor(config.getFpsWindow()), scenario.toPhysicsInput(),
                scenario.initialState(), scenario.getInitialStrategy());
        simulator.setPrecisionMode(scenario.isPrecisionMode());
        return simulator;
    }

    public AdaptiveConfig getConfig() {
        return config;
    }

    public StrategyRegistry<PhysicsIntegrator> getRegistry() {
        return registry;
    }
}
