package pe.edu.utp.poo.adaptive.plugins.fixtures;

import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;

/** Valida en estructura, pero su constructor falla: la fabrica debe envolver el error. */
@StrategyInfo(name = "Explota", language = "Java")
public class ExplodingConstructorFixture extends AbstractIntegrator {

    public ExplodingConstructorFixture() {
        super("explota");
        throw new IllegalStateException("fallo al construir");
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        return current;
    }
}
