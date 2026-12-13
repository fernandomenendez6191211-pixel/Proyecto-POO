package pe.edu.utp.poo.adaptive.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.rules.AdaptationRule;
import pe.edu.utp.poo.adaptive.domain.rules.Decision;
import pe.edu.utp.poo.adaptive.domain.rules.EnergyErrorRule;
import pe.edu.utp.poo.adaptive.domain.rules.LowFpsRule;
import pe.edu.utp.poo.adaptive.domain.rules.PrecisionModeRule;
import pe.edu.utp.poo.adaptive.domain.rules.PredicateRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Reglas de adaptacion")
class RulesTest {

    private final LowFpsRule lowFps = new LowFpsRule(30, 20, "euler");
    private final EnergyErrorRule energy = new EnergyErrorRule(0.05, 10, "verlet");
    private final PrecisionModeRule precision = new PrecisionModeRule(30, "rk4");

    @Test
    void lowFpsRuleMatchesBelowThreshold() {
        assertTrue(lowFps.matches(new Context(0, 22, 0.02, false)));
        assertFalse(lowFps.matches(new Context(0, 60, 0.02, false)));
        assertTrue(lowFps.explain(new Context(0, 22, 0, false)).contains("22.0"));
        assertEquals(30, lowFps.getMinFps());
    }

    @Test
    void energyRuleMatchesAboveMaximum() {
        Optional<Decision> d = energy.evaluate(new Context(0, 48, 0.08, false));
        assertTrue(d.isPresent());
        assertEquals("verlet", d.get().strategyId());
        assertEquals(EnergyErrorRule.NAME, d.get().ruleName());
        assertTrue(energy.evaluate(new Context(0, 48, 0.01, false)).isEmpty());
        assertEquals(0.05, energy.getMaxError());
    }

    @Test
    void precisionRuleFollowsUserFlag() {
        assertTrue(precision.matches(new Context(0, 35, 0, true)));
        assertFalse(precision.matches(new Context(0, 35, 0, false)));
        assertEquals("rk4", precision.targetStrategy());
        assertTrue(precision.toString().contains("prioridad 30"));
    }

    @Test
    void rulesSortByDescendingPriority() {
        List<AdaptationRule> rules = new ArrayList<>(List.of(energy, precision, lowFps));
        Collections.sort(rules);
        assertEquals(List.of(precision, lowFps, energy), rules);
    }

    @Test
    void predicateRuleUsesLambdas() {
        PredicateRule late = new PredicateRule("tarde", 5, "verlet", c -> c.step() > 100, c -> "paso " + c.step());
        assertTrue(late.matches(new Context(101, 60, 0, false)));
        assertFalse(late.matches(new Context(10, 60, 0, false)));
        assertEquals("paso 101", late.explain(new Context(101, 60, 0, false)));
    }

    @Test
    void invalidRulesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new LowFpsRule(0, 1, "euler"));
        assertThrows(IllegalArgumentException.class, () -> new EnergyErrorRule(1.5, 1, "verlet"));
        assertThrows(NullPointerException.class, () -> new PrecisionModeRule(1, null));
        assertThrows(IllegalArgumentException.class,
                () -> new PredicateRule(" ", 1, "x", c -> true, c -> ""));
        assertThrows(NullPointerException.class, () -> new Decision(null, "r", "m"));
    }
}
