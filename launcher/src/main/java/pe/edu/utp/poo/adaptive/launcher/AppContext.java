package pe.edu.utp.poo.adaptive.launcher;

import pe.edu.utp.poo.adaptive.core.AdaptiveSystem;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.scenario.DefaultScenarios;
import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.persistence.ConnectionProvider;
import pe.edu.utp.poo.adaptive.persistence.DatabaseConfig;
import pe.edu.utp.poo.adaptive.persistence.SimulationHistoryService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * @brief Contexto de la aplicacion: nucleo adaptativo + persistencia (opcional).
 *
 * Si la base de datos no esta disponible, la simulacion sigue funcionando y se
 * informa el motivo (degradacion controlada).
 */
public final class AppContext {

    /** Ruta relativa del JSON externo editable. */
    public static final Path CONFIG_RELATIVE = Path.of("config", "adaptive-config.json");

    private AdaptiveSystem system;
    private final Path configPath;
    private final DatabaseConfig databaseConfig;
    private final SimulationHistoryService history;
    private final String databaseStatus;

    private AppContext(AdaptiveSystem system, Path configPath, DatabaseConfig databaseConfig,
                       SimulationHistoryService history, String databaseStatus) {
        this.system = system;
        this.configPath = configPath;
        this.databaseConfig = databaseConfig;
        this.history = history;
        this.databaseStatus = databaseStatus;
    }

    /**
     * Arranca todo.
     *
     * @param explicitConfig ruta de configuracion dada por argumento (o null)
     * @param useDatabase    false para omitir la base de datos
     * @return contexto listo
     */
    public static AppContext start(Path explicitConfig, boolean useDatabase) {
        Path configPath = explicitConfig != null ? explicitConfig : locateConfig(Path.of(""));
        AdaptiveSystem system = AdaptiveSystem.bootstrap(configPath);

        DatabaseConfig dbConfig = DatabaseConfig.fromEnvironment();
        SimulationHistoryService history = null;
        String status;
        if (!useDatabase) {
            status = "Base de datos desactivada (--no-db)";
        } else {
            try {
                SimulationHistoryService service = new SimulationHistoryService(ConnectionProvider.of(dbConfig));
                int inserted = service.initialize(DefaultScenarios.all());
                history = service;
                status = "Conectado a " + dbConfig.url()
                        + (inserted > 0 ? " (" + inserted + " escenarios iniciales creados)" : "");
            } catch (AdaptiveException ex) {
                status = "Sin base de datos: " + ex.getMessage();
            }
        }
        return new AppContext(system, configPath, dbConfig, history, status);
    }

    /** Busca config/adaptive-config.json en la carpeta actual o hasta tres carpetas padre. */
    static Path locateConfig(Path start) {
        Path dir = start.toAbsolutePath();
        for (int i = 0; i < 4 && dir != null; i++) {
            Path candidate = dir.resolve(CONFIG_RELATIVE);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        return start.toAbsolutePath().resolve(CONFIG_RELATIVE);
    }

    /** Guarda la configuracion en JSON y recarga el nucleo con ella. */
    public void applyAndSave(AdaptiveConfig newConfig) {
        new ConfigLoader().save(newConfig, configPath);
        this.system = AdaptiveSystem.bootstrap(newConfig);
    }

    public AdaptiveSystem system() {
        return system;
    }

    public Optional<SimulationHistoryService> history() {
        return Optional.ofNullable(history);
    }

    public String databaseStatus() {
        return databaseStatus;
    }

    public DatabaseConfig databaseConfig() {
        return databaseConfig;
    }

    public Path configPath() {
        return configPath;
    }
}
