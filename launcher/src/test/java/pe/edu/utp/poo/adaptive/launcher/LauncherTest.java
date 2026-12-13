package pe.edu.utp.poo.adaptive.launcher;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.launcher.gui.MainFrame;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

@DisplayName("Launcher: consola, contexto y GUI")
class LauncherTest {

    @AfterEach
    void clearDbProperty() {
        System.clearProperty("DB_URL");
    }

    private static void useMemoryDatabase() {
        System.setProperty("DB_URL", "jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
    }

    @Test
    void optionsAreParsed() {
        Main.Options o = Main.Options.parse("--console", "--no-db", "--config=x.json");
        assertTrue(o.console());
        assertFalse(o.useDatabase());
        assertEquals(Path.of("x.json"), o.config());
        assertFalse(Main.Options.parse().help());
        assertTrue(Main.Options.parse("--help").help());
    }

    @Test
    void consoleRunsAllScenariosAndPersists(@TempDir Path dir) {
        useMemoryDatabase();
        AppContext context = AppContext.start(dir.resolve("no-existe.json"), true);
        assertTrue(context.history().isPresent(), context.databaseStatus());

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int code = new ConsoleApp(context, new PrintStream(buffer, true, StandardCharsets.UTF_8)).run();
        String out = buffer.toString(StandardCharsets.UTF_8);

        assertEquals(0, code, out);
        assertTrue(out.contains("TODOS LOS ESCENARIOS OK"));
        assertTrue(out.contains("rk4 - Runge-Kutta 4 [Scala"));
        assertTrue(out.contains("[cambio] paso 0: verlet -> euler"));
        assertEquals(4, context.history().orElseThrow().runs().count());
        assertEquals(3, context.history().orElseThrow().events().count());
    }

    @Test
    void worksWithoutDatabase(@TempDir Path dir) {
        AppContext context = AppContext.start(dir.resolve("c.json"), false);
        assertTrue(context.history().isEmpty());
        assertTrue(context.databaseStatus().contains("--no-db"));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        assertEquals(0, new ConsoleApp(context, new PrintStream(buffer, true, StandardCharsets.UTF_8)).run());
    }

    @Test
    void badDatabaseDegradesGracefully(@TempDir Path dir) {
        System.setProperty("DB_URL", "jdbc:mysql://127.0.0.1:1/no_existe?connectTimeout=500");
        AppContext context = AppContext.start(dir.resolve("c.json"), true);
        assertTrue(context.history().isEmpty());
        assertTrue(context.databaseStatus().startsWith("Sin base de datos"), context.databaseStatus());
    }

    @Test
    void configCanBeSavedAndApplied(@TempDir Path dir) {
        Path file = dir.resolve("config/adaptive-config.json");
        AppContext context = AppContext.start(file, false);
        AdaptiveConfig config = new ConfigLoader().loadDefault();
        config.setCooldownSteps(5);
        context.applyAndSave(config);
        assertTrue(Files.exists(file));
        assertEquals(5, context.system().getConfig().getCooldownSteps());
        assertEquals(file, AppContext.locateConfig(dir));
    }

    @Test
    void mainWindowBuildsAllTabs() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "sin pantalla (CI): se omite la prueba de GUI");
        useMemoryDatabase();
        AppContext context = AppContext.start(null, true);
        AtomicReference<Integer> tabs = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame(context);
            frame.getSimulationPanel().rebuild();
            tabs.set(frame.getTabs().getTabCount());
            frame.dispose();
        });
        assertEquals(4, tabs.get());
    }
}
