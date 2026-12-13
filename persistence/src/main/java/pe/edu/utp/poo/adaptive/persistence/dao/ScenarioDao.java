package pe.edu.utp.poo.adaptive.persistence.dao;

import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.persistence.ConnectionProvider;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * @brief CRUD de la tabla {@code scenario}.
 */
public class ScenarioDao extends AbstractJdbcDao<Scenario> {

    private static final List<String> COLUMNS = List.of("name", "description", "mass", "stiffness", "dt",
            "steps", "render_cost_ms", "precision_mode", "initial_strategy", "created_at");

    public ScenarioDao(ConnectionProvider provider) {
        super(provider);
    }

    @Override
    protected String table() {
        return "scenario";
    }

    @Override
    protected List<String> columns() {
        return COLUMNS;
    }

    @Override
    protected void bind(PreparedStatement ps, Scenario s) throws SQLException {
        ps.setString(1, s.getName().trim());
        ps.setString(2, s.getDescription());
        ps.setDouble(3, s.getMass());
        ps.setDouble(4, s.getStiffness());
        ps.setDouble(5, s.getDt());
        ps.setInt(6, s.getSteps());
        ps.setDouble(7, s.getRenderCostMs());
        ps.setBoolean(8, s.isPrecisionMode());
        ps.setString(9, s.getInitialStrategy());
        ps.setTimestamp(10, timestamp(s.getCreatedAt()));
    }

    @Override
    protected Scenario map(ResultSet rs) throws SQLException {
        Scenario s = new Scenario();
        mapBase(rs, s);
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        s.setMass(rs.getDouble("mass"));
        s.setStiffness(rs.getDouble("stiffness"));
        s.setDt(rs.getDouble("dt"));
        s.setSteps(rs.getInt("steps"));
        s.setRenderCostMs(rs.getDouble("render_cost_ms"));
        s.setPrecisionMode(rs.getBoolean("precision_mode"));
        s.setInitialStrategy(rs.getString("initial_strategy"));
        return s;
    }

    /** Busca un escenario por su nombre (unico). */
    public Optional<Scenario> findByName(String name) {
        return query("SELECT * FROM scenario WHERE name = ?", ps -> ps.setString(1, name))
                .stream().findFirst();
    }

    /** Busqueda parcial por nombre (LIKE, sin distinguir mayusculas). */
    public List<Scenario> search(String text) {
        String pattern = "%" + (text == null ? "" : text.trim().toLowerCase()) + "%";
        return query("SELECT * FROM scenario WHERE LOWER(name) LIKE ? ORDER BY name",
                ps -> ps.setString(1, pattern));
    }
}
