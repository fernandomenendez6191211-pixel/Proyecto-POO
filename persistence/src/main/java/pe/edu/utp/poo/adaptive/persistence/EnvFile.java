package pe.edu.utp.poo.adaptive.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @brief Lector minimo de archivos {@code .env} (CLAVE=valor).
 *
 * Las credenciales viven en {@code .env}, que esta en {@code .gitignore};
 * en GitHub solo se sube {@code .env.example}.
 */
public final class EnvFile {

    private EnvFile() {
    }

    /**
     * Interpreta lineas CLAVE=valor; ignora vacias y comentarios (#).
     *
     * @param lines lineas del archivo
     * @return mapa clave &rarr; valor
     */
    public static Map<String, String> parse(List<String> lines) {
        Map<String, String> values = new LinkedHashMap<>();
        lines.stream()
                .map(String::trim)
                .filter(l -> !l.isEmpty() && !l.startsWith("#") && l.contains("="))
                .forEach(l -> {
                    int eq = l.indexOf('=');
                    String key = l.substring(0, eq).trim();
                    String value = unquote(l.substring(eq + 1).trim());
                    if (!key.isEmpty()) {
                        values.put(key, value);
                    }
                });
        return values;
    }

    /** Lee un archivo .env; vacio si no existe. */
    public static Map<String, String> read(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            return Map.of();
        }
        try {
            return parse(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo leer " + file, ex);
        }
    }

    /**
     * Busca {@code .env} en la carpeta dada y hasta tres carpetas padre
     * (asi funciona tanto desde la raiz como desde el modulo launcher).
     */
    public static Optional<Path> locate(Path start) {
        Path dir = start == null ? null : start.toAbsolutePath();
        for (int i = 0; i < 4 && dir != null; i++) {
            Path candidate = dir.resolve(".env");
            if (Files.isRegularFile(candidate)) {
                return Optional.of(candidate);
            }
            dir = dir.getParent();
        }
        return Optional.empty();
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
