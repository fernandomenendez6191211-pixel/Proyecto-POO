package pe.edu.utp.poo.adaptive.persistence.dao;

import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.persistence.ConnectionProvider;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * @brief CRUD de la tabla {@code simulation_run}.
 */
public class SimulationRunDao extends AbstractJdbcDao<SimulationRun> {

    private static final List<String> COLUMNS = List.of("scenario_id", "scenario_name", "initial_strategy",
            "final_strategy", "steps", "avg_fps", "max_energy_error", "final_energy_error", "switches",
            "duration_ms", "created_at");

    public SimulationRunDao(ConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected String table() {
        return "simulation_run";
    }

    @Override
    protected List<String> columns() {
        return COLUMNS;
    }

    @Override
    protected void bind(PreparedStatement ps, SimulationRun r) throws SQLException {
        setNullableInt(ps, 1, r.getScenarioId());
        ps.setString(2, r.getScenarioName());
        ps.setString(3, r.getInitialStrategy());
        ps.setString(4, r.getFinalStrategy());
        ps.setInt(5, r.getSteps());
        ps.setDouble(6, r.getAvgFps());
        ps.setDouble(7, r.getMaxEnergyError());
        ps.setDouble(8, r.getFinalEnergyError());
        ps.setInt(9, r.getSwitches());
        ps.setLong(10, r.getDurationMs());
        ps.setTimestamp(11, timestamp(r.getCreatedAt()));
    }

    @Override
    protected SimulationRun map(ResultSet rs) throws SQLException {
        SimulationRun r = new SimulationRun();
        mapBase(rs, r);
        int scenarioId = rs.getInt("scenario_id");
        r.setScenarioId(rs.wasNull() ? null : scenarioId);
        r.setScenarioName(rs.getString("scenario_name"));
        r.setInitialStrategy(rs.getString("initial_strategy"));
        r.setFinalStrategy(rs.getString("final_strategy"));
        r.setSteps(rs.getInt("steps"));
        r.setAvgFps(rs.getDouble("avg_fps"));
        r.setMaxEnergyError(rs.getDouble("max_energy_error"));
        r.setFinalEnergyError(rs.getDouble("final_energy_error"));
        r.setSwitches(rs.getInt("switches"));
        r.setDurationMs(rs.getLong("duration_ms"));
        return r;
    }

    /** Ejecuciones de un escenario, la mas reciente primero. */
    public List<SimulationRun> findByScenario(int scenarioId) {
        return query("SELECT * FROM simulation_run WHERE scenario_id = ? ORDER BY id DESC",
                ps -> ps.setInt(1, scenarioId));
    }

    /** Ultimas n ejecuciones. */
    public List<SimulationRun> findLatest(int limit) {
        return query("SELECT * FROM simulation_run ORDER BY id DESC LIMIT ?", ps -> ps.setInt(1, limit));
    }
}
