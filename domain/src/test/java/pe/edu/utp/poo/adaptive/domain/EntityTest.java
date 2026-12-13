package pe.edu.utp.poo.adaptive.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Entidades y validacion (Template Method)")
class EntityTest {

    private static Scenario valid() {
        return new Scenario("Prueba", "desc", 1, 4, 0.01, 100, 16, false, "euler");
    }

    @Test
    void validScenarioPasses() {
        Scenario s = valid();
        assertDoesNotThrow(s::validate);
        assertTrue(s.isNew());
        PhysicsState initial = s.initialState();
        assertEquals(2.0, initial.velocity().y(), 1e-12, "v = sqrt(k/m) * r");
        assertEquals(0.01, s.toPhysicsInput().dt());
        assertEquals("Prueba", s.toString());
    }

    @Test
    void invalidScenarioCollectsAllErrors() {
        Scenario s = new Scenario("", "x".repeat(300), 0, 0, 0.5, 0, -1, false, " ");
        ValidationException ex = assertThrows(ValidationException.class, s::validate);
        assertEquals(8, ex.getErrors().size(), ex.getMessage());
    }

    @Test
    void equalityIsById() {
        Scenario a = valid();
        Scenario b = valid();
        assertNotEquals(a, b, "sin id no son iguales");
        a.setId(5);
        b.setId(5);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new SimulationRun());
    }

    @Test
    void runAndEventValidation() {
        SimulationRun run = new SimulationRun();
        assertThrows(ValidationException.class, run::validate);
        run.setScenarioName("X");
        run.setInitialStrategy("euler");
        run.setFinalStrategy("verlet");
        assertDoesNotThrow(run::validate);
        assertTrue(run.toString().contains("euler -> verlet"));

        AdaptationEvent event = new AdaptationEvent(10, "euler", "verlet", "error-energia", "motivo", 60, 0.06);
        assertDoesNotThrow(event::validate);
        assertTrue(event.toString().contains("paso 10"));
        event.setToStrategy("");
        assertThrows(ValidationException.class, event::validate);
    }
}
