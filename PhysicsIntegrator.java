package pe.edu.utp.poo.adaptive.api;

import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;

/**
 * @brief Contrato especifico del simulador de fisica.
 *
 * Especializa {@link Strategy} con entrada {@link StepRequest} y salida
 * {@link PhysicsState}. Los tres plugins (dos en Java y uno en Scala) lo implementan;
 * el nucleo no sabe en que lenguaje estan escritos.
 */
public interface PhysicsIntegrator extends Strategy<StepRequest, PhysicsState> {

    /**
     * Calcula el siguiente estado de la particula.
     *
     * @param current estado actual
     * @param input   parametros fisicos (incluye dt)
     * @return estado en t + dt
     */
    PhysicsState nextState(PhysicsState current, PhysicsInput input);
}
