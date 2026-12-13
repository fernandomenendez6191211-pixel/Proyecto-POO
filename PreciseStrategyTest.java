package pe.edu.utp.poo.adaptive.plugins.scalaimpl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.api.Result;
import pe.edu.utp.poo.adaptive.api.StepRequest;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba escrita en Java que usa una clase compilada desde Scala:
 * demuestra la interoperabilidad Java &lt;-&gt; Scala en la misma JVM.
 */
@DisplayName("Plugin Scala: Runge-Kutta 4 (Precise)")
class PreciseStrategyTest {

    private static final PhysicsInput INPUT = PhysicsInput.spring(1.0, 4.0, 0.01);
    private static final PhysicsState START = PhysicsState.initial(new Vector2D(1, 0), new Vector2D(0, 2));

    @Test
    void scalaClassFulfilsTheJavaContract() {
        PhysicsIntegrator plugin = new PreciseStrategy();
        assertInstanceOf(AbstractIntegrator.class, plugin, "hereda de la clase abstracta Java");
        assertEquals("rk4", plugin.id());
        StrategyInfo info = PreciseStrategy.class.getAnnotation(StrategyInfo.class);
        assertNotNull(info, "la anotacion Java se conserva en el bytecode Scala");
        assertEquals("Scala", info.language());
        Result<PhysicsState> r = plugin.execute(new StepRequest(START, INPUT));
        assertTrue(r.success());
        assertEquals("rk4", r.strategyId());
    }

    @Test
    void matchesExactSolution() {
        // Solucion exacta: x(t) = (cos 2t, sin 2t)
        PreciseStrategy rk4 = new PreciseStrategy();
        PhysicsState s = START;
        for (int i = 0; i < 1000; i++) {
            s = rk4.nextState(s, INPUT);
        }
        double t = s.time();
        assertEquals(10.0, t, 1e-9);
        assertEquals(Math.cos(2 * t), s.position().x(), 1e-6);
        assertEquals(Math.sin(2 * t), s.position().y(), 1e-6);
        double e0 = INPUT.energy(START);
        assertTrue(Math.abs(INPUT.energy(s) - e0) / e0 < 1e-9);
    }

    @Test
    void supportsOnlyWhenAffordableOrRequested() {
        PreciseStrategy rk4 = new PreciseStrategy();
        assertTrue(rk4.supports(new Context(0, 10, 0, true)), "modo precision");
        assertTrue(rk4.supports(new Context(0, 60, 0, false)), "FPS de sobra");
        assertFalse(rk4.supports(new Context(0, 20, 0, false)), "FPS bajos sin precision");
        assertEquals(30.0, PreciseStrategy.MinFps());
    }
}
