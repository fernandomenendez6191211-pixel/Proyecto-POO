package pe.edu.utp.poo.adaptive.persistence;

import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.persistence.dao.AdaptationEventDao;
import pe.edu.utp.poo.adaptive.persistence.dao.ScenarioDao;
import pe.edu.utp.poo.adaptive.persistence.dao.SimulationRunDao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @brief Servicio de persistencia: agrupa los tres DAO y maneja transacciones.
 */
public class SimulationHistoryService {

    private final ConnectionProvider provider;
    private final ScenarioDao scenarios;
    private final SimulationRunDao runs;
    private final AdaptationEventDao events;

    public SimulationHistoryService(ConnectionProvider provider) {
        this.provider = provider;
        this.scenarios = new ScenarioDao(provider);
        this.runs = new SimulationRunDao(provider);
        this.events = new AdaptationEventDao(provider);
    }

    /**
     * Crea el esquema y carga los escenarios por defecto si la tabla esta vacia.
     *
     * @param defaults escenarios iniciales
     * @return cantidad de escenarios insertados
     */
    public int initialize(List<Scenario> defaults) {
        new SchemaInitializer(provider).initialize();
        if (scenarios.count() > 0) {
            return 0;
        }
        defaults.forEach(scenarios::create);
        return defaults.size();
    }

    /**
     * Guarda una ejecucion y sus eventos en una sola transaccion (todo o nada).
     *
     * @param run         ejecucion
     * @param runEvents   eventos de adaptacion
     * @return la ejecucion con id
     */
    public SimulationRun saveRun(SimulationRun run, List<AdaptationEvent> runEvents) {
        try (Connection c = provider.getConnection()) {
            boolean auto = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                runs.create(c, run);
                for (AdaptationEvent e : runEvents) {
                    e.setRunId(run.getId());
                    events.create(c, e);
                }
                c.commit();
                return run;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                run.setId(null);
                throw ex;
            } finally {
                c.setAutoCommit(auto);
            }
        } catch (SQLException ex) {
            throw new PersistenceException("No se pudo guardar la ejecucion: " + ex.getMessage(), ex);
        }
    }

    /** Elimina una ejecucion (sus eventos se borran en cascada). */
    public boolean deleteRun(int runId) {
        events.deleteByRun(runId);
        return runs.delete(runId);
    }

    /** @return cantidad de ejecuciones por estrategia final (estadistica con streams) */
    public Map<String, Long> runsByFinalStrategy() {
        return runs.findAll().stream()
                .collect(Collectors.groupingBy(SimulationRun::getFinalStrategy, Collectors.counting()));
    }

    /** @return escenarios indexados por id */
    public Map<Integer, Scenario> scenariosById() {
        return scenarios.findAll().stream()
                .collect(Collectors.toMap(Scenario::getId, Function.identity()));
    }

    public ScenarioDao scenarios() {
        return scenarios;
    }

    public SimulationRunDao runs() {
        return runs;
    }

    public AdaptationEventDao events() {
        return events;
    }
}
