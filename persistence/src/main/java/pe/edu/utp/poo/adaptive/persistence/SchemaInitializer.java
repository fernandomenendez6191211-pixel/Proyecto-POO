package pe.edu.utp.poo.adaptive.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @brief Ejecuta {@code db/schema.sql} (empaquetado en el classpath) al arrancar.
 */
public class SchemaInitializer {

    /** Recurso con el esquema. */
    public static final String SCHEMA_RESOURCE = "/db/schema.sql";

    private final ConnectionProvider provider;

    public SchemaInitializer(ConnectionProvider provider) {
        this.provider = provider;
    }

    /** Crea las tablas si no existen. */
    public void initialize() {
        List<String> statements = statements(readSchema());
        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (SQLException ex) {
            throw new PersistenceException("No se pudo crear el esquema: " + ex.getMessage(), ex);
        }
    }

    /**
     * Separa el script en sentencias (quita comentarios de linea).
     *
     * @param script texto SQL
     * @return sentencias sin el ';' final
     */
    public static List<String> statements(String script) {
        String withoutComments = script.lines()
                .filter(l -> !l.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));
        return Arrays.stream(withoutComments.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private static String readSchema() {
        try (InputStream in = SchemaInitializer.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (in == null) {
                throw new PersistenceException("No se encontro " + SCHEMA_RESOURCE + " en el classpath");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new PersistenceException("No se pudo leer " + SCHEMA_RESOURCE, ex);
        }
    }
}
