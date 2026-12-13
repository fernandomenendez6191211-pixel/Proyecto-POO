package pe.edu.utp.poo.adaptive.core.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @brief Configuracion completa del sistema adaptativo (archivo {@code adaptive-config.json}).
 */
public class AdaptiveConfig {

    private String defaultStrategy = "euler";
    private int cooldownSteps = 30;
    private int fpsWindow = 20;
    private List<String> pluginPackages = new ArrayList<>();
    private List<String> plugins = new ArrayList<>();
    private List<RuleConfig> rules = new ArrayList<>();

    /** Revisa coherencia basica; lanza {@link ConfigurationException} si algo falla. */
    public void validate() {
        List<String> problems = new ArrayList<>();
        if (defaultStrategy == null || defaultStrategy.isBlank()) {
            problems.add("defaultStrategy es obligatorio");
        }
        if (cooldownSteps < 0) {
            problems.add("cooldownSteps no puede ser negativo");
        }
        if (fpsWindow < 1) {
            problems.add("fpsWindow debe ser >= 1");
        }
        if (pluginPackages.isEmpty() && plugins.isEmpty()) {
            problems.add("Debe indicar pluginPackages o plugins");
        }
        rules.stream()
                .filter(r -> r.getName() == null || r.getTarget() == null)
                .findAny()
                .ifPresent(r -> problems.add("Cada regla necesita name y target"));
        if (!problems.isEmpty()) {
            throw new ConfigurationException(String.join("; ", problems));
        }
    }

    /** Busca la configuracion de una regla por nombre. */
    public Optional<RuleConfig> rule(String name) {
        return rules.stream().filter(r -> name.equals(r.getName())).findFirst();
    }

    public String getDefaultStrategy() {
        return defaultStrategy;
    }

    public void setDefaultStrategy(String defaultStrategy) {
        this.defaultStrategy = defaultStrategy;
    }

    public int getCooldownSteps() {
        return cooldownSteps;
    }

    public void setCooldownSteps(int cooldownSteps) {
        this.cooldownSteps = cooldownSteps;
    }

    public int getFpsWindow() {
        return fpsWindow;
    }

    public void setFpsWindow(int fpsWindow) {
        this.fpsWindow = fpsWindow;
    }

    public List<String> getPluginPackages() {
        return pluginPackages;
    }

    public void setPluginPackages(List<String> pluginPackages) {
        this.pluginPackages = pluginPackages == null ? new ArrayList<>() : new ArrayList<>(pluginPackages);
    }

    public List<String> getPlugins() {
        return plugins;
    }

    public void setPlugins(List<String> plugins) {
        this.plugins = plugins == null ? new ArrayList<>() : new ArrayList<>(plugins);
    }

    public List<RuleConfig> getRules() {
        return rules;
    }

    public void setRules(List<RuleConfig> rules) {
        this.rules = rules == null ? new ArrayList<>() : new ArrayList<>(rules);
    }
}
