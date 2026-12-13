package pe.edu.utp.poo.adaptive.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * @brief Lee y guarda {@link AdaptiveConfig} en formato JSON (Gson).
 *
 * Orden de busqueda: archivo externo (si existe) y, si no, el recurso
 * {@code /adaptive-config.json} empaquetado en el classpath.
 */
public class ConfigLoader {

    /** Nombre del recurso por defecto en el classpath. */
    public static final String DEFAULT_RESOURCE = "/adaptive-config.json";

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Carga la configuracion.
     *
     * @param external ruta opcional (puede ser null o no existir)
     * @return configuracion validada
     */
    public AdaptiveConfig load(Path external) {
        if (external != null && Files.isRegularFile(external)) {
            try (Reader reader = Files.newBufferedReader(external, StandardCharsets.UTF_8)) {
                return parse(reader, external.toString());
            } catch (IOException ex) {
                throw new ConfigurationException("No se pudo leer " + external, ex);
            }
        }
        return loadDefault();
    }

    /** Carga la configuracion empaquetada en el classpath. */
    public AdaptiveConfig loadDefault() {
        InputStream in = ConfigLoader.class.getResourceAsStream(DEFAULT_RESOURCE);
        if (in == null) {
            throw new ConfigurationException("No se encontro el recurso " + DEFAULT_RESOURCE);
        }
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return parse(reader, DEFAULT_RESOURCE);
        } catch (IOException ex) {
            throw new ConfigurationException("No se pudo leer " + DEFAULT_RESOURCE, ex);
        }
    }

    /** Convierte texto JSON en configuracion validada. */
    public AdaptiveConfig fromJson(String json) {
        return parse(new java.io.StringReader(json), "texto");
    }

    /** Serializa la configuracion como JSON legible. */
    public String toJson(AdaptiveConfig config) {
        return gson.toJson(Objects.requireNonNull(config, "config"));
    }

    /**
     * Guarda la configuracion (crea carpetas si hace falta).
     *
     * @param config configuracion a guardar
     * @param target archivo destino
     */
    public void save(AdaptiveConfig config, Path target) {
        config.validate();
        try {
            Path parent = target.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
                gson.toJson(config, writer);
            }
        } catch (IOException ex) {
            throw new ConfigurationException("No se pudo guardar " + target, ex);
        }
    }

    private AdaptiveConfig parse(Reader reader, String source) {
        try {
            AdaptiveConfig config = gson.fromJson(reader, AdaptiveConfig.class);
            if (config == null) {
                throw new ConfigurationException("Configuracion vacia en " + source);
            }
            config.validate();
            return config;
        } catch (JsonParseException ex) {
            throw new ConfigurationException("JSON invalido en " + source + ": " + ex.getMessage(), ex);
        }
    }
}
