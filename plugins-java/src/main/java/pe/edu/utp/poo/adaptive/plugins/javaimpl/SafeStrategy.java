package pe.edu.utp.poo.adaptive.plugins.javaimpl;

import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

/**
 * @brief Plugin Java B: integrador Velocity-Verlet (prioriza estabilidad).
 *
 * x(t+dt) = x + v dt + a dt^2 / 2 ; v(t+dt) = v + (a + a') dt / 2.
 * Es simplectico: la energia oscila alrededor del valor real y no se dispara.
 */
@StrategyInfo(name = "Velocity Verlet", language = "Java",
        description = "Simplectico, estable a largo plazo. Dos evaluaciones de fuerza por paso.", cost = 2)
public class SafeStrategy extends AbstractIntegrator {

    /** Identificador usado en reglas y configuracion. */
    public static final String ID = "verlet";

    /** Constructor publico sin argumentos (requerido por Reflection). */
    public SafeStrategy() {
        super(ID);
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        double dt = input.dt();
        Vector2D a = input.acceleration(current.position());
        Vector2D position = current.position()
                .plus(current.velocity().times(dt))
                .plus(a.times(0.5 * dt * dt));
        Vector2D aNext = input.acceleration(position);
        Vector2D velocity = current.velocity().plus(a.plus(aNext).times(0.5 * dt));
        return advance(current, input, position, velocity);
    }
}
