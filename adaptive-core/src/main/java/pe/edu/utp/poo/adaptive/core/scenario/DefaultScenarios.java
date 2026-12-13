package pe.edu.utp.poo.adaptive.core.scenario;

import pe.edu.utp.poo.adaptive.domain.entity.Scenario;

import java.util.List;

/**
 * @brief Escenarios de demostracion exigidos (tres) mas uno de control ("Normal").
 *
 * Fisica comun: m = 1 kg, k = 4 N/m, dt = 0.01 s (orbita circular de radio 1).
 * El "costo de render" fija la duracion simulada de cada cuadro y por tanto los FPS.
 */
public final class DefaultScenarios {

    public static final String NORMAL = "Normal";
    public static final String LOW_FPS = "FPS bajos";
    public static final String ENERGY_ERROR = "Error de energia";
    public static final String PRECISION = "Modo precision";

    private DefaultScenarios() {
    }

    /** @return escenarios nuevos (sin id) */
    public static List<Scenario> all() {
        return List.of(
                new Scenario(NORMAL, "60 FPS y error bajo: se mantiene Euler.",
                        1.0, 4.0, 0.01, 100, 16.6, false, "euler"),
                new Scenario(LOW_FPS, "Render pesado (45 ms/cuadro = 22 FPS): Verlet cambia a Euler.",
                        1.0, 4.0, 0.01, 300, 45.0, false, "verlet"),
                new Scenario(ENERGY_ERROR, "60 FPS; Euler acumula error > 5 % y cambia a Verlet.",
                        1.0, 4.0, 0.01, 600, 16.6, false, "euler"),
                new Scenario(PRECISION, "El usuario pide precision (35 FPS): se carga RK4 escrito en Scala.",
                        1.0, 4.0, 0.01, 600, 28.0, true, "euler")
        );
    }

    /** @return los tres escenarios obligatorios de la consigna */
    public static List<Scenario> required() {
        return all().stream().filter(s -> !NORMAL.equals(s.getName())).toList();
    }
}
