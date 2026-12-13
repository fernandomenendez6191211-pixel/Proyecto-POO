package pe.edu.utp.poo.adaptive.domain.rules;

import java.util.Objects;

/**
 * @brief Resultado de evaluar las reglas: que componente usar y por que.
 *
 * @param strategyId id de la estrategia elegida
 * @param ruleName   regla que tomo la decision
 * @param reason     motivo legible
 */
public record Decision(String strategyId, String ruleName, String reason) {

    public Decision {
        Objects.requireNonNull(strategyId, "strategyId");
        Objects.requireNonNull(ruleName, "ruleName");
        Objects.requireNonNull(reason, "reason");
    }
}
