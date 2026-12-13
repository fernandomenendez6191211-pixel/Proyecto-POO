package pe.edu.utp.poo.adaptive.plugins.fixtures;

import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;

/** Invalida: no tiene constructor publico sin argumentos. */
@StrategyInfo(name = "Sin constructor", language = "Java")
public class NoDefaultConstructorFixture extends AbstractIntegrator {

    public NoDefaultConstructorFixture(String id) {
        super(id);
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        return current;
    }
}
