package pe.edu.utp.poo.adaptive.core.fixtures;

import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;

/** Integrador que siempre falla (para probar la recuperacion del simulador). */
public class FailingIntegrator extends AbstractIntegrator {

    public FailingIntegrator(String id) {
        super(id);
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        throw new ArithmeticException("divergio");
    }
}
