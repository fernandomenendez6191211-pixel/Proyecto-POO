package pe.edu.utp.poo.adaptive.api;

import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;

import java.util.Objects;

/**
 * @brief Entrada de un paso de integracion: estado actual + parametros fisicos.
 *
 * @param current estado actual
 * @param input   parametros fisicos
 */
public record StepRequest(PhysicsState current, PhysicsInput input) {

    public StepRequest {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(input, "input");
    }
}
