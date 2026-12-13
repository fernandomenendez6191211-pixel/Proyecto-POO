package pe.edu.utp.poo.adaptive.plugins.javaimpl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.api.Result;
import pe.edu.utp.poo.adaptive.api.StepRequest;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Plugins Java: Euler (Fast) y Verlet (Safe)")
class JavaPluginsTest {

    private static final PhysicsInput INPUT = PhysicsInput.spring(1.0, 4.0, 0.01);
    private static final PhysicsState START = PhysicsState.initial(new Vector2D(1, 0), new Vector2D(0, 2));

    private static PhysicsState integrate(PhysicsIntegrator integrator, int steps) {
        PhysicsState s = START;
        for (int i = 0; i < steps; i++) {
            s = integrator.nextState(s, INPUT);
        }
        return s;
    }

    private static double relativeEnergyError(PhysicsState s) {
        double e0 = INPUT.energy(START);
        return Math.abs(INPUT.energy(s) - e0) / e0;
    }

    @Test
    void eulerEnergyGrowsByKnownFactor() {
        // Euler explicito en oscilador: E(n) = E0 * (1 + w^2 dt^2)^n, w^2 = k/m = 4
        int n = 100;
        double expected = Math.pow(1 + 4 * 0.01 * 0.01, n) - 1;
        assertEquals(expected, relativeEnergyError(integrate(new FastStrategy(), n)), 1e-9);
    }

    @Test
    void verletConservesEnergyLongTerm() {
        PhysicsState end = integrate(new SafeStrategy(), 10_000);
        assertTrue(relativeEnergyError(end) < 5e-4, "error " + relativeEnergyError(end));
        assertEquals(100.0, end.time(), 1e-6);
    }

    @Test
    void verletIsMoreStableThanEuler() {
        double euler = relativeEnergyError(integrate(new FastStrategy(), 1000));
        double verlet = relativeEnergyError(integrate(new SafeStrategy(), 1000));
        assertTrue(verlet < euler / 100, "verlet=" + verlet + " euler=" + euler);
    }

    @Test
    void polymorphismThroughTheSameContract() {
        List<PhysicsIntegrator> plugins = List.of(new FastStrategy(), new SafeStrategy());
        Map<String, Result<PhysicsState>> results = plugins.stream()
                .collect(Collectors.toMap(PhysicsIntegrator::id, p -> p.execute(new StepRequest(START, INPUT))));
        assertEquals(2, results.size());
        results.values().forEach(r -> assertTrue(r.success()));
        assertEquals(1.0, results.get("euler").value().position().x(), 1e-12, "Euler no mueve x en el 1er paso");
        assertTrue(results.get("verlet").value().position().x() < 1.0, "Verlet ya incluye la aceleracion");
    }

    @Test
    void pluginsAreAnnotatedForReflection() {
        StrategyInfo fast = FastStrategy.class.getAnnotation(StrategyInfo.class);
        StrategyInfo safe = SafeStrategy.class.getAnnotation(StrategyInfo.class);
        assertNotNull(fast);
        assertNotNull(safe);
        assertEquals("Java", fast.language());
        assertTrue(safe.cost() > fast.cost());
        assertEquals("euler", new FastStrategy().id());
        assertEquals("verlet", new SafeStrategy().id());
    }
}
