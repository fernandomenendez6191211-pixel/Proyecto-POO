package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.core.config.ConfigurationException;
import pe.edu.utp.poo.adaptive.core.config.RuleConfig;
import pe.edu.utp.poo.adaptive.domain.rules.AdaptationRule;
import pe.edu.utp.poo.adaptive.domain.rules.EnergyErrorRule;
import pe.edu.utp.poo.adaptive.domain.rules.LowFpsRule;
import pe.edu.utp.poo.adaptive.domain.rules.PrecisionModeRule;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * @brief Convierte las reglas del JSON en objetos {@link AdaptationRule}.
 *
 * Usa un mapa nombre &rarr; constructor (lambdas) en lugar de un switch.
 */
public final class RuleFactory {

    private static final Map<String, Function<RuleConfig, AdaptationRule>> BUILDERS = Map.of(
            LowFpsRule.NAME, rc -> new LowFpsRule(threshold(rc, 30.0), rc.getPriority(), rc.getTarget()),
            EnergyErrorRule.NAME, rc -> new EnergyErrorRule(threshold(rc, 0.05), rc.getPriority(), rc.getTarget()),
            PrecisionModeRule.NAME, rc -> new PrecisionModeRule(rc.getPriority(), rc.getTarget())
    );

    private RuleFactory() {
    }

    /**
     * @param configs reglas configuradas
     * @return reglas habilitadas, ordenadas por prioridad descendente
     * @throws ConfigurationException si una regla tiene nombre desconocido
     */
    public static List<AdaptationRule> fromConfig(Collection<RuleConfig> configs) {
        return configs.stream()
                .filter(RuleConfig::isEnabled)
                .map(RuleFactory::build)
                .sorted()
                .toList();
    }

    private static AdaptationRule build(RuleConfig rc) {
        Function<RuleConfig, AdaptationRule> builder = BUILDERS.get(rc.getName());
        if (builder == null) {
            throw new ConfigurationException("Regla desconocida: " + rc.getName()
                    + ". Validas: " + BUILDERS.keySet());
        }
        try {
            return builder.apply(rc);
        } catch (IllegalArgumentException ex) {
            throw new ConfigurationException("Regla " + rc.getName() + " invalida: " + ex.getMessage(), ex);
        }
    }

    private static double threshold(RuleConfig rc, double fallback) {
        return rc.getThreshold() == null ? fallback : rc.getThreshold();
    }
}
