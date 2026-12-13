package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.rules.Decision;

/**
 * @brief Lo ocurrido en un paso: contexto medido, decision, estado resultante.
 *
 * @param step         numero de paso ejecutado (empieza en 1)
 * @param context      metricas usadas para decidir
 * @param decision     decision del motor
 * @param state        nuevo estado de la particula
 * @param energy       energia del nuevo estado
 * @param elapsedNanos tiempo del integrador
 */
public record StepSnapshot(long step, Context context, Decision decision, PhysicsState state,
                           double energy, long elapsedNanos) {
}
