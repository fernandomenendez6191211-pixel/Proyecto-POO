package pe.edu.utp.poo.adaptive.launcher;

import pe.edu.utp.poo.adaptive.core.engine.SimulationListener;
import pe.edu.utp.poo.adaptive.core.engine.SimulationReport;
import pe.edu.utp.poo.adaptive.core.scenario.DefaultScenarios;
import pe.edu.utp.poo.adaptive.core.scenario.ScenarioRunner;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.persistence.SimulationHistoryService;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Modo consola: corre los escenarios, muestra el registro de adaptacion,
 *        verifica el resultado esperado y guarda todo en la base de datos.
 */
public class ConsoleApp {

    /** Estrategia final esperada en cada escenario (verificacion automatica). */
    static final Map<String, String> EXPECTED = new LinkedHashMap<>();

    static {
        EXPECTED.put(DefaultScenarios.NORMAL, "euler");
        EXPECTED.put(DefaultScenarios.LOW_FPS, "euler");
        EXPECTED.put(DefaultScenarios.ENERGY_ERROR, "verlet");
        EXPECTED.put(DefaultScenarios.PRECISION, "rk4");
    }

    private final AppContext context;
    private final PrintStream out;

    public ConsoleApp(AppContext context, PrintStream out) {
        this.context = context;
        this.out = out;
    }

    /** @return 0 si todos los escenarios terminaron con la estrategia esperada */
    public int run() {
        out.println("==============================================================");
        out.println(" SISTEMA ADAPTATIVO JAVA + SCALA  -  Simulador de fisica");
        out.println("==============================================================");
        out.println("Configuracion : " + context.configPath()
                + (context.configPath().toFile().isFile() ? "" : " (no existe: se usa la interna)"));
        out.println("Base de datos : " + context.databaseStatus());
        out.println();
        out.println("Plugins descubiertos por Reflection:");
        context.system().getDescriptors().forEach(d -> out.println("  + " + d + "  <- " + d.className()));
        context.system().getRejected().forEach((cls, why) -> out.println("  - rechazado " + cls + ": " + why));
        out.println();
        out.println("Reglas activas (prioridad descendente):");
        context.system().getSimulatorFactory().newEngine().getRules().forEach(r -> out.println("  * " + r));
        out.println();

        ScenarioRunner runner = context.system().newScenarioRunner();
        List<SimulationReport> reports = new ArrayList<>();
        int failures = 0;
        for (Scenario scenario : scenarios()) {
            out.println("--- Escenario: " + scenario.getName() + " - " + scenario.getDescription());
            SimulationReport report = runner.run(scenario,
                    SimulationListener.switches(e -> out.println("    [cambio] " + e)));
            reports.add(report);
            String expected = EXPECTED.get(scenario.getName());
            boolean ok = expected == null || expected.equals(report.finalStrategy());
            failures += ok ? 0 : 1;
            out.println("    resultado: " + report.summary());
            out.println("    uso por estrategia: " + report.usage());
            out.println("    verificacion: " + (ok ? "OK" : "FALLO (se esperaba " + expected + ")"));
            context.history().ifPresent(h -> persist(h, scenario, report));
        }

        out.println();
        out.println("Resumen:");
        reports.forEach(r -> out.println("  " + r.summary()));
        context.history().ifPresent(this::printHistory);
        out.println();
        out.println(failures == 0 ? "TODOS LOS ESCENARIOS OK" : failures + " escenario(s) con resultado inesperado");
        return failures == 0 ? 0 : 1;
    }

    private List<Scenario> scenarios() {
        // Usa los escenarios guardados en la base si existen; si no, los de fabrica
        return context.history()
                .map(h -> h.scenarios().findAll())
                .filter(list -> !list.isEmpty())
                .orElseGet(DefaultScenarios::all);
    }

    private void persist(SimulationHistoryService history, Scenario scenario, SimulationReport report) {
        SimulationRun run = history.saveRun(report.toEntity(scenario.getId()), report.events());
        out.println("    guardado en BD: simulation_run.id = " + run.getId()
                + " con " + report.events().size() + " evento(s)");
    }

    private void printHistory(SimulationHistoryService history) {
        out.println();
        out.println("Historial en BD: " + history.runs().count() + " ejecuciones, "
                + history.events().count() + " eventos. Por estrategia final: " + history.runsByFinalStrategy());
        history.runs().findLatest(5).forEach(r -> out.println("  " + r));
    }
}
