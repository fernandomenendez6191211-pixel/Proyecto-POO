package pe.edu.utp.poo.adaptive.plugins.javaimpl;

import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

/**
 * @brief Plugin Java A: integrador de Euler explicito (prioriza FPS).
 *
 * x(t+dt) = x + v dt ; v(t+dt) = v + a(x) dt.
 * Es el mas barato (una evaluacion de fuerza por paso) pero no conserva la
 * energia: en un oscilador la energia crece en cada paso.
 */
@StrategyInfo(name = "Euler explicito", language = "Java",
        description = "Una evaluacion de fuerza por paso. Rapido pero acumula error de energia.", cost = 1)
public class FastStrategy extends AbstractIntegrator {

    /** Identificador usado en reglas y configuracion. */
    public static final String ID = "euler";

    /** Constructor publico sin argumentos (requerido por Reflection). */
    public FastStrategy() {
        super(ID);
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        double dt = input.dt();
        Vector2D a = input.acceleration(current.position());
        Vector2D position = current.position().plus(current.velocity().times(dt));
        Vector2D velocity = current.velocity().plus(a.times(dt));
        return advance(current, input, position, velocity);
    }
}
