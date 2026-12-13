package pe.edu.utp.poo.adaptive.domain.rules;

import pe.edu.utp.poo.adaptive.domain.model.Context;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @brief Regla construida con lambdas (programacion funcional).
 *
 * Ejemplo:
 * <pre>
 * new PredicateRule("demo", 5, "verlet", c -&gt; c.step() &gt; 100, c -&gt; "paso &gt; 100");
 * </pre>
 */
public class PredicateRule extends AbstractRule {

    private final Predicate<Context> condition;
    private final Function<Context, String> explanation;

    public PredicateRule(String name, int priority, String targetStrategy,
                         Predicate<Context> condition, Function<Context, String> explanation) {
        super(name, priority, targetStrategy);
        this.condition = Objects.requireNonNull(condition, "condition");
        this.explanation = Objects.requireNonNull(explanation, "explanation");
    }

    @Override
    public boolean matches(Context context) {
        return condition.test(context);
    }

    @Override
    public String explain(Context context) {
        return explanation.apply(context);
    }
}
