package pe.edu.utp.poo.adaptive.persistence.dao;

import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.persistence.ConnectionProvider;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * @brief CRUD de la tabla {@code adaptation_event}.
 */
public class AdaptationEventDao extends AbstractJdbcDao<AdaptationEvent> {

    private static final int REASON_MAX = 255;
    private static final List<String> COLUMNS = List.of("run_id", "step", "from_strategy", "to_strategy",
            "rule_name", "reason", "fps", "energy_error", "created_at");

    public AdaptationEventDao(ConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected String table() {
        return "adaptation_event";
    }

    @Override
    protected List<String> columns() {
        return COLUMNS;
    }

    @Override
    protected void bind(PreparedStatement ps, AdaptationEvent e) throws SQLException {
        setNullableInt(ps, 1, e.getRunId());
        ps.setLong(2, e.getStep());
        ps.setString(3, e.getFromStrategy());
        ps.setString(4, e.getToStrategy());
        ps.setString(5, e.getRuleName());
        String reason = e.getReason() == null ? "" : e.getReason();
        ps.setString(6, reason.length() > REASON_MAX ? reason.substring(0, REASON_MAX) : reason);
        ps.setDouble(7, e.getFps());
        ps.setDouble(8, Math.min(e.getEnergyError(), 1e12));
        ps.setTimestamp(9, timestamp(e.getCreatedAt()));
    }

    @Override
    protected AdaptationEvent map(ResultSet rs) throws SQLException {
        AdaptationEvent e = new AdaptationEvent();
        mapBase(rs, e);
        e.setRunId(rs.getInt("run_id"));
        e.setStep(rs.getLong("step"));
        e.setFromStrategy(rs.getString("from_strategy"));
        e.setToStrategy(rs.getString("to_strategy"));
        e.setRuleName(rs.getString("rule_name"));
        e.setReason(rs.getString("reason"));
        e.setFps(rs.getDouble("fps"));
        e.setEnergyError(rs.getDouble("energy_error"));
        return e;
    }

    /** Eventos de una ejecucion, en orden de paso. */
    public List<AdaptationEvent> findByRun(int runId) {
        return query("SELECT * FROM adaptation_event WHERE run_id = ? ORDER BY step, id",
                ps -> ps.setInt(1, runId));
    }

    /** Elimina los eventos de una ejecucion; devuelve cuantos borro. */
    public int deleteByRun(int runId) {
        return execute("DELETE FROM adaptation_event WHERE run_id = ?", ps -> ps.setInt(1, runId));
    }
}
