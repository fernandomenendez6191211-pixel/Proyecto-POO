package pe.edu.utp.poo.adaptive.core.reflect;

import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.engine.StrategyRegistry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * @brief Orquesta el ciclo Reflection completo: descubrir &rarr; validar &rarr; construir &rarr; registrar.
 */
public class PluginLoader {

    private static final Logger LOG = Logger.getLogger(PluginLoader.class.getName());

    private final PluginDiscovery discovery;
    private final PluginFactory factory;

    public PluginLoader() {
        this(new PluginDiscovery(), new PluginFactory(new PluginValidator()));
    }

    public PluginLoader(PluginDiscovery discovery, PluginFactory factory) {
        this.discovery = discovery;
        this.factory = factory;
    }

    /**
     * Resultado de la carga.
     *
     * @param registry    plugins validos registrados por id
     * @param descriptors metadatos de los plugins cargados
     * @param rejected    clase &rarr; motivo de rechazo
     */
    public record LoadReport(StrategyRegistry<PhysicsIntegrator> registry,
                             List<PluginDescriptor> descriptors,
                             Map<String, String> rejected) {
    }

    /**
     * Carga todos los plugins indicados por la configuracion.
     *
     * @param config configuracion (paquetes y clases)
     * @return reporte con registro, descriptores y rechazados
     * @throws PluginLoadException si no se pudo cargar ningun plugin
     */
    public LoadReport load(AdaptiveConfig config) {
        Set<String> candidates = discovery.discover(config.getPlugins(), config.getPluginPackages());
        StrategyRegistry<PhysicsIntegrator> registry = new StrategyRegistry<>();
        List<PluginDescriptor> descriptors = new ArrayList<>();
        Map<String, String> rejected = new LinkedHashMap<>();

        for (String className : candidates) {
            try {
                Class<?> type = discovery.loadClass(className);
                PhysicsIntegrator plugin = factory.create(type, PhysicsIntegrator.class);
                registry.register(plugin);
                descriptors.add(PluginDescriptor.of(plugin));
                LOG.fine(() -> "Plugin cargado: " + className);
            } catch (PluginLoadException | IllegalArgumentException ex) {
                rejected.put(className, ex.getMessage());
                LOG.fine(() -> "Plugin rechazado: " + className + " -> " + ex.getMessage());
            }
        }
        if (registry.isEmpty()) {
            throw new PluginLoadException("No se cargo ningun plugin. Rechazados: " + rejected);
        }
        return new LoadReport(registry, List.copyOf(descriptors), Map.copyOf(rejected));
    }
}
