package pe.edu.utp.poo.adaptive.core.config;

/**
 * @brief Configuracion de una regla tal como aparece en el JSON.
 *
 * Clase mutable simple (JavaBean) para que Gson pueda leerla y escribirla.
 */
public class RuleConfig {

    private String name;
    private boolean enabled = true;
    private int priority;
    private String target;
    private Double threshold;

    public RuleConfig() {
        // requerido por Gson
    }

    public RuleConfig(String name, int priority, String target, Double threshold) {
        this.name = name;
        this.priority = priority;
        this.target = target;
        this.threshold = threshold;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public Double getThreshold() {
        return threshold;
    }

    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }
}
