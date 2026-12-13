package pe.edu.utp.poo.adaptive.domain.model;

import java.util.Objects;

/**
 * @brief Estado de la particula en un instante: posicion, velocidad y tiempo.
 *
 * Es el valor que producen los integradores ({@code nextState}). Es inmutable.
 *
 * @param position posicion (m)
 * @param velocity velocidad (m/s)
 * @param time     tiempo simulado (s)
 */
public record PhysicsState(Vector2D position, Vector2D velocity, double time) {

    /** Valida que no haya componentes nulas ni tiempo negativo. */
    public PhysicsState {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(velocity, "velocity");
        if (time < 0 || !Double.isFinite(time)) {
            throw new IllegalArgumentException("Tiempo invalido: " + time);
        }
    }

    /** @return estado inicial con tiempo 0 */
    public static PhysicsState initial(Vector2D position, Vector2D velocity) {
        return new PhysicsState(position, velocity, 0.0);
    }
}
