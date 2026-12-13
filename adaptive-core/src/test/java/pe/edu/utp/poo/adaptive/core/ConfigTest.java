package pe.edu.utp.poo.adaptive.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.config.ConfigurationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Configuracion JSON")
class ConfigTest {

    private final ConfigLoader loader = new ConfigLoader();

    @Test
    void defaultConfigIsPackaged() {
        AdaptiveConfig config = loader.loadDefault();
        assertEquals("euler", config.getDefaultStrategy());
        assertEquals(3, config.getPlugins().size());
        assertEquals(3, config.getRules().size());
        assertEquals(30.0, config.rule("fps-bajos").orElseThrow().getThreshold());
    }

    @Test
    void saveAndLoadRoundTrip(@TempDir Path dir) {
        AdaptiveConfig config = loader.loadDefault();
        config.setCooldownSteps(99);
        Path file = dir.resolve("sub/config.json");
        loader.save(config, file);
        assertTrue(Files.exists(file));
        AdaptiveConfig again = loader.load(file);
        assertEquals(99, again.getCooldownSteps());
        assertEquals(loader.toJson(config), loader.toJson(again));
    }

    @Test
    void missingExternalFileFallsBackToDefault(@TempDir Path dir) {
        assertEquals("euler", loader.load(dir.resolve("no-existe.json")).getDefaultStrategy());
        assertEquals("euler", loader.load(null).getDefaultStrategy());
    }

    @Test
    void invalidJsonIsReported(@TempDir Path dir) throws IOException {
        Path bad = dir.resolve("bad.json");
        Files.writeString(bad, "{ esto no es json");
        assertThrows(ConfigurationException.class, () -> loader.load(bad));
        assertThrows(ConfigurationException.class, () -> loader.fromJson(""));
        ConfigurationException ex = assertThrows(ConfigurationException.class,
                () -> loader.fromJson("{\"defaultStrategy\":\"\",\"fpsWindow\":0,\"cooldownSteps\":-1}"));
        assertTrue(ex.getMessage().contains("defaultStrategy"));
        assertTrue(ex.getMessage().contains("fpsWindow"));
        assertTrue(ex.getMessage().contains("pluginPackages"));
        assertThrows(ConfigurationException.class,
                () -> loader.fromJson("{\"plugins\":[\"x\"],\"rules\":[{\"priority\":1}]}"));
    }
}
