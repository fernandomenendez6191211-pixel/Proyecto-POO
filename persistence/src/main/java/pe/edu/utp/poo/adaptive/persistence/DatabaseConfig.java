package pe.edu.utp.poo.adaptive.persistence;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/**
 * @brief Datos de conexion JDBC. Nunca se escriben en el codigo fuente.
 *
 * Prioridad: propiedad del sistema (-DDB_URL=...) &gt; variable de entorno &gt;
 * archivo {@code .env} &gt; valor por defecto (H2 embebido en la carpeta del usuario).
 *
 * @param url      URL JDBC
 * @param user     usuario
 * @param password clave
 */
public record DatabaseConfig(String url, String user, String password) {

    /** Base H2 embebida por defecto (no requiere instalar nada). */
    public static final String DEFAULT_URL =
            "jdbc:h2:~/.adaptive-poo/adaptive-db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH";

    public DatabaseConfig {
        Objects.requireNonNull(url, "url");
        if (!url.startsWith("jdbc:")) {
            throw new IllegalArgumentException("La URL JDBC debe empezar con jdbc:");
        }
        user = user == null ? "" : user;
        password = password == null ? "" : password;
    }

    /** Configuracion leida del entorno y del .env encontrado desde la carpeta actual. */
    public static DatabaseConfig fromEnvironment() {
        Map<String, String> dotenv = EnvFile.locate(Path.of("")).map(EnvFile::read).orElse(Map.of());
        return resolve(System.getenv(), dotenv);
    }

    /**
     * Resuelve la configuracion a partir de dos fuentes (facilita las pruebas).
     *
     * @param env    variables de entorno
     * @param dotenv contenido del .env
     * @return configuracion final
     */
    public static DatabaseConfig resolve(Map<String, String> env, Map<String, String> dotenv) {
        String url = pick("DB_URL", env, dotenv, DEFAULT_URL);
        String user = pick("DB_USER", env, dotenv, "sa");
        String password = pick("DB_PASSWORD", env, dotenv, "");
        return new DatabaseConfig(url, user, password);
    }

    private static String pick(String key, Map<String, String> env, Map<String, String> dotenv, String fallback) {
        String fromProperty = System.getProperty(key);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }
        String fromEnv = env.get(key);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        String fromFile = dotenv.get(key);
        return fromFile != null && !fromFile.isBlank() ? fromFile : fallback;
    }

    /** @return true si apunta a MySQL */
    public boolean isMySql() {
        return url.startsWith("jdbc:mysql:");
    }

    /** No imprime la clave. */
    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", user=" + user + ", password=****]";
    }
}
