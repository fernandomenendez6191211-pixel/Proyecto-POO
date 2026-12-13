package pe.edu.utp.poo.adaptive.domain.model;

/**
 * @brief Parametros fisicos que no cambian durante la simulacion.
 *
 * Modelo: oscilador armonico 2D (particula unida a un resorte al origen),
 * F = -k x + F_ext. Es un buen banco de pruebas porque su energia mecanica
 * debe conservarse: asi se puede medir el error de cada integrador.
 *
 * @param mass          masa de la particula (kg), &gt; 0
 * @param stiffness     constante del resorte k (N/m), &gt;= 0
 * @param externalForce fuerza externa constante (N)
 * @param dt            paso de tiempo (s), &gt; 0
 */
public record PhysicsInput(double mass, double stiffness, Vector2D externalForce, double dt) {

    /** Valida los parametros fisicos. */
    public PhysicsInput {
        if (!(mass > 0)) {
            throw new IllegalArgumentException("La masa debe ser > 0");
        }
        if (stiffness < 0) {
            throw new IllegalArgumentException("La constante k no puede ser negativa");
        }
        if (!(dt > 0) || dt > 1) {
            throw new IllegalArgumentException("dt debe estar en (0, 1]");
        }
        externalForce = externalForce == null ? Vector2D.ZERO : externalForce;
    }

    /** Crea una entrada sin fuerza externa. */
    public static PhysicsInput spring(double mass, double stiffness, double dt) {
        return new PhysicsInput(mass, stiffness, Vector2D.ZERO, dt);
    }

    /**
     * Aceleracion en una posicion: a = (-k x + F_ext) / m.
     *
     * @param position posicion actual
     * @return aceleracion
     */
    public Vector2D acceleration(Vector2D position) {
        return position.times(-stiffness).plus(externalForce).times(1.0 / mass);
    }

    /**
     * Energia mecanica total: cinetica + potencial elastica - trabajo de la fuerza externa.
     *
     * @param state estado a evaluar
     * @return energia (J)
     */
    public double energy(PhysicsState state) {
        double kinetic = 0.5 * mass * state.velocity().lengthSquared();
        double potential = 0.5 * stiffness * state.position().lengthSquared()
                - externalForce.dot(state.position());
        return kinetic + potential;
    }
}
