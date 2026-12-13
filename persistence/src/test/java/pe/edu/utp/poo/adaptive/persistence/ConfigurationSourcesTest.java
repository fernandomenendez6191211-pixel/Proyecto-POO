package pe.edu.utp.poo.adaptive.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Credenciales fuera del codigo (.env) y esquema SQL")
class ConfigurationSourcesTest {

    @Test
    void envFileParsing() {
        Map<String, String> values = EnvFile.parse(List.of(
                "# comentario", "", "DB_URL=jdbc:mysql://localhost:3306/x", "DB_USER = 'app' ",
                "DB_PASSWORD=\"s3cr3t=1\"", "SIN_IGUAL", "=vacio"));
        assertEquals("jdbc:mysql://localhost:3306/x", values.get("DB_URL"));
        assertEquals("app", values.get("DB_USER"));
        assertEquals("s3cr3t=1", values.get("DB_PASSWORD"));
        assertEquals(3, values.size());
    }

    @Test
    void envFileIsLocatedInParentFolders(@TempDir Path root) throws IOException {
        Path child = Files.createDirectories(root.resolve("launcher/sub"));
        Files.writeString(root.resolve(".env"), "DB_USER=desde_padre\n");
        Path found = EnvFile.locate(child).orElseThrow();
        assertEquals("desde_padre", EnvFile.read(found).get("DB_USER"));
        assertTrue(EnvFile.read(root.resolve("no-existe")).isEmpty());
    }

    @Test
    void resolutionPriorityAndDefaults() {
        DatabaseConfig defaults = DatabaseConfig.resolve(Map.of(), Map.of());
        assertEquals(DatabaseConfig.DEFAULT_URL, defaults.url());
        assertFalse(defaults.isMySql());

        DatabaseConfig fromFile = DatabaseConfig.resolve(Map.of(),
                Map.of("DB_URL", "jdbc:mysql://h/db", "DB_USER", "u", "DB_PASSWORD", "clave"));
        assertTrue(fromFile.isMySql());
        assertFalse(fromFile.toString().contains("clave"), "toString no muestra la clave");

        DatabaseConfig envWins = DatabaseConfig.resolve(Map.of("DB_USER", "env"), Map.of("DB_USER", "file"));
        assertEquals("env", envWins.user());
        assertThrows(IllegalArgumentException.class, () -> new DatabaseConfig("mysql://sin-jdbc", "", ""));
    }

    @Test
    void schemaScriptIsSplitIntoStatements() {
        List<String> statements = SchemaInitializer.statements("-- comentario;\nCREATE TABLE a (x INT);\n\n"
                + "CREATE TABLE b (y INT);  ");
        assertEquals(List.of("CREATE TABLE a (x INT)", "CREATE TABLE b (y INT)"), statements);
    }
}
