package pe.edu.utp.poo.adaptive.domain.entity;

import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import java.util.List;

/**
 * @brief Escenario de simulacion (tabla {@code scenario}).
 *
 * Define la fisica (masa, k, dt), cuantos pasos correr, cuanto "cuesta" dibujar
 * cada cuadro (simula carga de render y por tanto baja los FPS), si se pide
 * modo precision y con que estrategia arranca.
 */
public class Scenario extends BaseEntity {

    private String name;
    private String description;
    private double mass = 1.0;
    private double stiffness = 4.0;
    private double dt = 0.01;
    private int steps = 600;
    private double renderCostMs = 16.0;
    private boolean precisionMode;
    private String initialStrategy = "euler";

    public Scenario() {
        super();
    }

    /** Constructor completo (sin id). */
    public Scenario(String name, String description, double mass, double stiffness, double dt,
                    int steps, double renderCostMs, boolean precisionMode, String initialStrategy) {
        this();
        this.name = name;
        this.description = description;
        this.mass = mass;
        this.stiffness = stiffness;
        this.dt = dt;
        this.steps = steps;
        this.renderCostMs = renderCostMs;
        this.precisionMode = precisionMode;
        this.initialStrategy = initialStrategy;
    }

    /** @return parametros fisicos derivados del escenario */
    public PhysicsInput toPhysicsInput() {
        return PhysicsInput.spring(mass, stiffness, dt);
    }

    /**
     * Estado inicial: particula en (1, 0) con la velocidad exacta de una orbita circular
     * (v = omega * r, omega = sqrt(k/m)). La solucion exacta es un circulo de radio 1.
     */
    public PhysicsState initialState() {
        double omega = Math.sqrt(stiffness / mass);
        return PhysicsState.initial(new Vector2D(1.0, 0.0), new Vector2D(0.0, omega));
    }

    @Override
    protected void collectErrors(List<String> errors) {
        if (name == null || name.isBlank()) {
            errors.add("El nombre es obligatorio");
        } else if (name.length() > 80) {
            errors.add("El nombre no debe superar 80 caracteres");
        }
        if (description != null && description.length() > 255) {
            errors.add("La descripcion no debe superar 255 caracteres");
        }
        if (!(mass > 0)) {
            errors.add("La masa debe ser mayor que 0");
        }
        if (!(stiffness > 0)) {
            errors.add("La constante k debe ser mayor que 0");
        }
        if (!(dt > 0) || dt > 0.1) {
            errors.add("dt debe estar entre 0 y 0.1");
        }
        if (steps < 1 || steps > 1_000_000) {
            errors.add("Los pasos deben estar entre 1 y 1 000 000");
        }
        if (renderCostMs < 0 || renderCostMs > 1000) {
            errors.add("El costo de render debe estar entre 0 y 1000 ms");
        }
        if (initialStrategy == null || initialStrategy.isBlank()) {
            errors.add("La estrategia inicial es obligatoria");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getMass() {
        return mass;
    }

    public void setMass(double mass) {
        this.mass = mass;
    }

    public double getStiffness() {
        return stiffness;
    }

    public void setStiffness(double stiffness) {
        this.stiffness = stiffness;
    }

    public double getDt() {
        return dt;
    }

    public void setDt(double dt) {
        this.dt = dt;
    }

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public double getRenderCostMs() {
        return renderCostMs;
    }

    public void setRenderCostMs(double renderCostMs) {
        this.renderCostMs = renderCostMs;
    }

    public boolean isPrecisionMode() {
        return precisionMode;
    }

    public void setPrecisionMode(boolean precisionMode) {
        this.precisionMode = precisionMode;
    }

    public String getInitialStrategy() {
        return initialStrategy;
    }

    public void setInitialStrategy(String initialStrategy) {
        this.initialStrategy = initialStrategy;
    }

    @Override
    public String toString() {
        return name;
    }
}
