package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.rules.AdaptationRule;
import pe.edu.utp.poo.adaptive.domain.rules.Decision;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @brief Motor de adaptacion: aqui esta lo "autoadaptativo".
 *
 * Evalua las reglas por prioridad y elige la primera recomendacion que exista en
 * el registro y que soporte el contexto ({@code supports}). Aplica un
 * enfriamiento (cooldown) para evitar cambios en cada cuadro.
 */
public class AdaptationEngine {

    /** Nombre de "regla" cuando ninguna regla aplica. */
    public static final String KEEP = "sin-cambio";
    /** Nombre de "regla" cuando el cambio se pospone por enfriamiento. */
    public static final String COOLDOWN = "enfriamiento";
    /** Nombre de "regla" cuando se usa la estrategia por defecto. */
    public static final String DEFAULT = "por-defecto";

    private final List<AdaptationRule> rules;
    private final StrategyRegistry<PhysicsIntegrator> registry;
    private final String defaultStrategy;
    private final int cooldownSteps;
    private long lastSwitchStep = Long.MIN_VALUE / 2;

    public AdaptationEngine(List<AdaptationRule> rules, StrategyRegistry<PhysicsIntegrator> registry,
                            String defaultStrategy, int cooldownSteps) {
        this.rules = rules.stream().sorted().toList();
        this.registry = Objects.requireNonNull(registry, "registry");
        if (!registry.contains(defaultStrategy)) {
            throw new IllegalArgumentException("La estrategia por defecto '" + defaultStrategy
                    + "' no esta registrada. Disponibles: " + registry.ids());
        }
        this.defaultStrategy = defaultStrategy;
        if (cooldownSteps < 0) {
            throw new IllegalArgumentException("cooldownSteps < 0");
        }
        this.cooldownSteps = cooldownSteps;
    }

    /**
     * Decide que estrategia usar en este paso.
     *
     * @param context   metricas actuales
     * @param currentId estrategia activa (puede ser null al inicio)
     * @return decision (si cambia el id, se registra el paso del cambio)
     */
    public Decision decide(Context context, String currentId) {
        boolean currentUsable = currentId != null && registry.find(currentId)
                .map(s -> s.supports(context)).orElse(false);

        Decision proposal = firstApplicable(context)
                .orElseGet(() -> currentUsable
                        ? new Decision(currentId, KEEP, "Ninguna regla aplica: se mantiene " + currentId)
                        : new Decision(defaultStrategy, DEFAULT, "Se usa la estrategia por defecto"));

        boolean changes = !proposal.strategyId().equals(currentId);
        boolean inCooldown = context.step() - lastSwitchStep < cooldownSteps;
        if (changes && currentUsable && inCooldown) {
            return new Decision(currentId, COOLDOWN, "Cambio a " + proposal.strategyId()
                    + " pospuesto (enfriamiento de " + cooldownSteps + " pasos)");
        }
        if (changes) {
            lastSwitchStep = context.step();
        }
        return proposal;
    }

    private Optional<Decision> firstApplicable(Context context) {
        return rules.stream()
                .map(rule -> rule.evaluate(context))
                .flatMap(Optional::stream)
                .filter(d -> registry.find(d.strategyId()).map(s -> s.supports(context)).orElse(false))
                .findFirst();
    }

    /** Reinicia el enfriamiento (al reiniciar la simulacion). */
    public void reset() {
        lastSwitchStep = Long.MIN_VALUE / 2;
    }

    public List<AdaptationRule> getRules() {
        return rules;
    }

    public String getDefaultStrategy() {
        return defaultStrategy;
    }

    public int getCooldownSteps() {
        return cooldownSteps;
    }
}
