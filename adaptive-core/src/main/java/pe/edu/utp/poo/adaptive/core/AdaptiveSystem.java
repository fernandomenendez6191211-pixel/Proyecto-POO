package pe.edu.utp.poo.adaptive.core;

import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.engine.SimulatorFactory;
import pe.edu.utp.poo.adaptive.core.engine.StrategyRegistry;
import pe.edu.utp.poo.adaptive.core.reflect.PluginDescriptor;
import pe.edu.utp.poo.adaptive.core.reflect.PluginLoader;
import pe.edu.utp.poo.adaptive.core.scenario.ScenarioRunner;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * @brief Fachada del nucleo: carga configuracion y plugins y expone las fabricas.
 */
public final class AdaptiveSystem {

    private final AdaptiveConfig config;
    private final PluginLoader.LoadReport plugins;
    private final SimulatorFactory simulatorFactory;

    private AdaptiveSystem(AdaptiveConfig config, PluginLoader.LoadReport plugins) {
        this.config = config;
        this.plugins = plugins;
        this.simulatorFactory = new SimulatorFactory(config, plugins.registry());
    }

    /**
     * Arranca el nucleo.
     *
     * @param externalConfig JSON externo opcional (si no existe se usa el del classpath)
     * @return sistema listo
     */
    public static AdaptiveSystem bootstrap(Path externalConfig) {
        AdaptiveConfig config = new ConfigLoader().load(externalConfig);
        return bootstrap(config);
    }

    /** Arranca el nucleo con una configuracion ya cargada. */
    public static AdaptiveSystem bootstrap(AdaptiveConfig config) {
        config.validate();
        return new AdaptiveSystem(config, new PluginLoader().load(config));
    }

    public AdaptiveConfig getConfig() {
        return config;
    }

    public StrategyRegistry<PhysicsIntegrator> getRegistry() {
        return plugins.registry();
    }

    public List<PluginDescriptor> getDescriptors() {
        return plugins.descriptors();
    }

    public Map<String, String> getRejected() {
        return plugins.rejected();
    }

    public SimulatorFactory getSimulatorFactory() {
        return simulatorFactory;
    }

    public ScenarioRunner newScenarioRunner() {
        return new ScenarioRunner(simulatorFactory);
    }
}
