package pe.edu.utp.poo.adaptive.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.model.Particle;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Modelo fisico")
class ModelTest {

    @Test
    void vectorOperationsAreImmutable() {
        Vector2D a = new Vector2D(1, 2);
        Vector2D b = new Vector2D(3, -1);
        assertEquals(new Vector2D(4, 1), a.plus(b));
        assertEquals(new Vector2D(-2, 3), a.minus(b));
        assertEquals(new Vector2D(2, 4), a.times(2));
        assertEquals(1.0, a.dot(b), 1e-12);
        assertEquals(5.0, a.lengthSquared(), 1e-12);
        assertEquals(Math.sqrt(5), a.length(), 1e-12);
        assertEquals(new Vector2D(1, 2), a, "a no debe cambiar");
        assertEquals("(1.0000, 2.0000)", a.toString());
    }

    @Test
    void vectorRejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException.class, () -> new Vector2D(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> new Vector2D(0, Double.POSITIVE_INFINITY));
    }

    @Test
    void springAccelerationAndEnergy() {
        PhysicsInput input = PhysicsInput.spring(2.0, 8.0, 0.01);
        Vector2D a = input.acceleration(new Vector2D(1, 0));
        assertEquals(-4.0, a.x(), 1e-12);
        PhysicsState s = PhysicsState.initial(new Vector2D(1, 0), new Vector2D(0, 2));
        // E = 1/2 m v^2 + 1/2 k x^2 = 0.5*2*4 + 0.5*8*1 = 8
        assertEquals(8.0, input.energy(s), 1e-12);
    }

    @Test
    void externalForceIsIncluded() {
        PhysicsInput input = new PhysicsInput(1.0, 0.0, new Vector2D(0, -9.8), 0.01);
        assertEquals(-9.8, input.acceleration(Vector2D.ZERO).y(), 1e-12);
        PhysicsInput noForce = new PhysicsInput(1.0, 1.0, null, 0.01);
        assertEquals(Vector2D.ZERO, noForce.externalForce());
    }

    @Test
    void invalidPhysicsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PhysicsInput.spring(0, 1, 0.01));
        assertThrows(IllegalArgumentException.class, () -> PhysicsInput.spring(1, -1, 0.01));
        assertThrows(IllegalArgumentException.class, () -> PhysicsInput.spring(1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new PhysicsState(Vector2D.ZERO, Vector2D.ZERO, -1));
        assertThrows(NullPointerException.class, () -> new PhysicsState(null, Vector2D.ZERO, 0));
    }

    @Test
    void particleKeepsBoundedTrail() {
        Particle p = new Particle("p", PhysicsState.initial(Vector2D.ZERO, Vector2D.ZERO), 3);
        for (int i = 1; i <= 5; i++) {
            p.advanceTo(new PhysicsState(new Vector2D(i, 0), Vector2D.ZERO, i));
        }
        assertEquals(3, p.getTrail().size());
        assertEquals(new Vector2D(5, 0), p.getState().position());
        assertEquals(new Vector2D(3, 0), p.getTrail().get(0));
        assertEquals("p", p.getName());
        assertThrows(UnsupportedOperationException.class, () -> p.getTrail().clear());
        assertThrows(IllegalArgumentException.class,
                () -> new Particle("x", PhysicsState.initial(Vector2D.ZERO, Vector2D.ZERO), 0));
    }

    @Test
    void contextValidatesAndConverts() {
        Context c = new Context(3, 60, 0.05, false);
        assertEquals(5.0, c.energyErrorPercent(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> new Context(-1, 60, 0, false));
        assertThrows(IllegalArgumentException.class, () -> new Context(0, -1, 0, false));
        assertThrows(IllegalArgumentException.class, () -> new Context(0, 1, Double.NaN, false));
        assertTrue(new Context(0, 0, 0, true).precisionMode());
    }
}
