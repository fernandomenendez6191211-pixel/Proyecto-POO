package pe.edu.utp.poo.adaptive.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.domain.ValidationException;
import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CRUD JDBC real contra H2 en memoria (modo MySQL), un esquema nuevo por prueba.
 */
@DisplayName("Persistencia JDBC (CRUD)")
class JdbcCrudTest {

    private SimulationHistoryService service;

    @BeforeEach
    void setUp() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        service = new SimulationHistoryService(ConnectionProvider.of(new DatabaseConfig(url, "sa", "")));
        service.initialize(List.of(
                new Scenario("Base", "escenario base", 1, 4, 0.01, 100, 16, false, "euler"),
                new Scenario("Precision", "rk4", 1, 4, 0.01, 50, 28, true, "euler")));
    }

    private static SimulationRun run(Integer scenarioId) {
        SimulationRun r = new SimulationRun();
        r.setScenarioId(scenarioId);
        r.setScenarioName("Base");
        r.setInitialStrategy("euler");
        r.setFinalStrategy("verlet");
        r.setSteps(600);
        r.setAvgFps(60);
        r.setMaxEnergyError(0.05);
        r.setFinalEnergyError(0.05);
        r.setSwitches(1);
        r.setDurationMs(10);
        return r;
    }

    @Test
    void initializeSeedsOnlyOnce() {
        assertEquals(2, service.scenarios().count());
        assertEquals(0, service.initialize(List.of(new Scenario("Otro", "", 1, 1, 0.01, 1, 1, false, "euler"))));
        assertEquals(2, service.scenarios().count());
    }

    @Test
    void scenarioCrudCycle() {
        // CREATE
        Scenario s = service.scenarios().create(new Scenario("Nuevo", "d", 2, 8, 0.02, 10, 30, false, "verlet"));
        assertNotNull(s.getId());
        // READ
        Scenario read = service.scenarios().findById(s.getId()).orElseThrow();
        assertEquals("Nuevo", read.getName());
        assertEquals(8.0, read.getStiffness());
        assertEquals("verlet", read.getInitialStrategy());
        assertNotNull(read.getCreatedAt());
        assertEquals(3, service.scenarios().findAll().size());
        assertTrue(service.scenarios().findByName("Nuevo").isPresent());
        assertEquals(1, service.scenarios().search("nue").size());
        // UPDATE
        read.setSteps(999);
        read.setPrecisionMode(true);
        assertTrue(service.scenarios().update(read));
        Scenario updated = service.scenarios().findById(s.getId()).orElseThrow();
        assertEquals(999, updated.getSteps());
        assertTrue(updated.isPrecisionMode());
        // DELETE
        assertTrue(service.scenarios().delete(s.getId()));
        assertTrue(service.scenarios().findById(s.getId()).isEmpty());
        assertFalse(service.scenarios().delete(s.getId()));
    }

    @Test
    void constraintsAndValidationAreEnforced() {
        assertThrows(PersistenceException.class,
                () -> service.scenarios().create(new Scenario("Base", "duplicado", 1, 4, 0.01, 1, 1, false, "euler")));
        assertThrows(ValidationException.class,
                () -> service.scenarios().create(new Scenario("", "", -1, 4, 0.01, 1, 1, false, "euler")));
        Scenario ghost = new Scenario("Fantasma", "", 1, 4, 0.01, 1, 1, false, "euler");
        assertThrows(PersistenceException.class, () -> service.scenarios().update(ghost), "sin id");
        ghost.setId(12345);
        assertFalse(service.scenarios().update(ghost));
        Scenario base = service.scenarios().findByName("Base").orElseThrow();
        assertThrows(PersistenceException.class, () -> service.scenarios().create(base), "ya tiene id");
    }

    @Test
    void runIsSavedWithEventsInOneTransaction() {
        int scenarioId = service.scenarios().findByName("Base").orElseThrow().getId();
        AdaptationEvent e1 = new AdaptationEvent(122, "euler", "verlet", "error-energia", "x".repeat(400), 60, 0.05);
        AdaptationEvent e2 = new AdaptationEvent(300, "verlet", "euler", "fps-bajos", "FPS bajos", 20, 0.05);
        SimulationRun saved = service.saveRun(run(scenarioId), List.of(e1, e2));

        assertNotNull(saved.getId());
        List<AdaptationEvent> events = service.events().findByRun(saved.getId());
        assertEquals(2, events.size());
        assertEquals(122, events.get(0).getStep());
        assertEquals(255, events.get(0).getReason().length(), "motivo recortado al tamano de la columna");
        assertEquals(1, service.runs().findByScenario(scenarioId).size());
        assertEquals(Map.of("verlet", 1L), service.runsByFinalStrategy());
        assertEquals(1, service.runs().findLatest(10).size());
    }

    @Test
    void failedTransactionIsRolledBack() {
        AdaptationEvent bad = new AdaptationEvent(1, "euler", "", "", "", 60, 0);   // invalido
        SimulationRun r = run(null);
        assertThrows(ValidationException.class, () -> service.saveRun(r, List.of(bad)));
        assertNull(r.getId());
        assertEquals(0, service.runs().count(), "no quedo la ejecucion a medias");
    }

    @Test
    void deletingRunsAndScenariosKeepsIntegrity() {
        Scenario base = service.scenarios().findByName("Base").orElseThrow();
        SimulationRun saved = service.saveRun(run(base.getId()),
                List.of(new AdaptationEvent(5, "euler", "rk4", "modo-precision", "precision", 35, 0)));
        // borrar escenario: la ejecucion queda con scenario_id NULL (ON DELETE SET NULL)
        assertTrue(service.scenarios().delete(base.getId()));
        assertNull(service.runs().findById(saved.getId()).orElseThrow().getScenarioId());
        // borrar ejecucion: se van sus eventos
        assertTrue(service.deleteRun(saved.getId()));
        assertEquals(0, service.events().count());
        assertEquals(1, service.scenariosById().size());
    }
}
