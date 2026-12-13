package pe.edu.utp.poo.adaptive.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.reflect.PluginDescriptor;
import pe.edu.utp.poo.adaptive.core.reflect.PluginDiscovery;
import pe.edu.utp.poo.adaptive.core.reflect.PluginFactory;
import pe.edu.utp.poo.adaptive.core.reflect.PluginLoadException;
import pe.edu.utp.poo.adaptive.core.reflect.PluginLoader;
import pe.edu.utp.poo.adaptive.core.reflect.PluginValidator;
import pe.edu.utp.poo.adaptive.plugins.fixtures.AbstractFixture;
import pe.edu.utp.poo.adaptive.plugins.fixtures.ExplodingConstructorFixture;
import pe.edu.utp.poo.adaptive.plugins.fixtures.NoDefaultConstructorFixture;
import pe.edu.utp.poo.adaptive.plugins.fixtures.NotAnIntegratorFixture;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Reflection: descubrir, validar y construir")
class ReflectionTest {

    private static final String JAVA_FAST = "pe.edu.utp.poo.adaptive.plugins.javaimpl.FastStrategy";
    private static final String JAVA_SAFE = "pe.edu.utp.poo.adaptive.plugins.javaimpl.SafeStrategy";
    private static final String SCALA_PRECISE = "pe.edu.utp.poo.adaptive.plugins.scalaimpl.PreciseStrategy";

    private final PluginDiscovery discovery = new PluginDiscovery();
    private final PluginValidator validator = new PluginValidator();

    @Test
    void scanFindsJavaAndScalaPluginsWithoutReferencingThem() {
        List<String> found = discovery.scanPackages(List.of("pe.edu.utp.poo.adaptive.plugins"));
        assertTrue(found.containsAll(List.of(JAVA_FAST, JAVA_SAFE, SCALA_PRECISE)), found.toString());
        assertTrue(found.stream().noneMatch(n -> n.contains("$")), "sin clases internas ni companion");
        assertTrue(found.contains(NotAnIntegratorFixture.class.getName()), "las anotadas invalidas tambien se ven");
    }

    @Test
    void discoverMergesExplicitAndScannedWithoutDuplicates() {
        Set<String> all = discovery.discover(List.of(JAVA_FAST), List.of("pe.edu.utp.poo.adaptive.plugins.javaimpl"));
        assertEquals(List.of(JAVA_FAST, JAVA_SAFE), List.copyOf(all));
        assertThrows(PluginLoadException.class, () -> discovery.loadClass("no.existe.Clase"));
    }

    @Test
    void validatorExplainsEveryProblem() {
        assertTrue(validator.isValid(discovery.loadClass(SCALA_PRECISE), PhysicsIntegrator.class));
        assertTrue(validator.problems(AbstractFixture.class, PhysicsIntegrator.class).contains("es abstracta o interfaz"));
        assertTrue(validator.problems(NoDefaultConstructorFixture.class, PhysicsIntegrator.class)
                .contains("no tiene constructor publico sin argumentos"));
        assertTrue(validator.problems(NotAnIntegratorFixture.class, PhysicsIntegrator.class)
                .contains("no implementa PhysicsIntegrator"));
        assertTrue(validator.problems(String.class, PhysicsIntegrator.class).contains("falta la anotacion @StrategyInfo"));
        assertTrue(validator.problems(PhysicsIntegrator.class, PhysicsIntegrator.class).contains("es abstracta o interfaz"));
    }

    @Test
    void factoryBuildsTypedInstancesAndWrapsErrors() {
        PluginFactory factory = new PluginFactory(validator);
        PhysicsIntegrator rk4 = factory.create(discovery.loadClass(SCALA_PRECISE), PhysicsIntegrator.class);
        assertEquals("rk4", rk4.id());
        PluginLoadException rejected = assertThrows(PluginLoadException.class,
                () -> factory.create(AbstractFixture.class, PhysicsIntegrator.class));
        assertTrue(rejected.getMessage().contains("rechazada"));
        PluginLoadException exploded = assertThrows(PluginLoadException.class,
                () -> factory.create(ExplodingConstructorFixture.class, PhysicsIntegrator.class));
        assertTrue(exploded.getMessage().contains("fallo al construir"));
    }

    @Test
    void loaderRegistersValidPluginsAndReportsRejected() {
        AdaptiveConfig config = new ConfigLoader().loadDefault();
        config.getPlugins().add("no.existe.Plugin");
        PluginLoader.LoadReport report = new PluginLoader().load(config);

        assertEquals(Set.of("euler", "verlet", "rk4"), report.registry().ids());
        Map<String, String> languages = report.descriptors().stream()
                .collect(Collectors.toMap(PluginDescriptor::id, PluginDescriptor::language));
        assertEquals(Map.of("euler", "Java", "verlet", "Java", "rk4", "Scala"), languages);
        assertEquals(5, report.rejected().size(), report.rejected().toString());
        assertTrue(report.rejected().containsKey("no.existe.Plugin"));
        assertTrue(report.descriptors().get(0).toString().contains("costo"));
    }

    @Test
    void loaderFailsWhenNothingIsValid() {
        AdaptiveConfig config = new AdaptiveConfig();
        config.setPlugins(List.of(NotAnIntegratorFixture.class.getName()));
        assertThrows(PluginLoadException.class, () -> new PluginLoader().load(config));
        assertFalse(validator.isValid(NotAnIntegratorFixture.class, PhysicsIntegrator.class));
    }
}
