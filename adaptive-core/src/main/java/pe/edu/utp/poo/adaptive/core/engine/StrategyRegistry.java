package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.api.Strategy;
import pe.edu.utp.poo.adaptive.domain.model.Context;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @brief Registro generico de estrategias indexado por id.
 *
 * @tparam S tipo de estrategia (acotado: debe ser una {@link Strategy})
 */
public class StrategyRegistry<S extends Strategy<?, ?>> {

    private final Map<String, S> strategies = new LinkedHashMap<>();

    /**
     * Registra una estrategia.
     *
     * @throws IllegalArgumentException si el id ya existe
     */
    public void register(S strategy) {
        Objects.requireNonNull(strategy, "strategy");
        S previous = strategies.putIfAbsent(strategy.id(), strategy);
        if (previous != null) {
            throw new IllegalArgumentException("Id de estrategia duplicado: " + strategy.id());
        }
    }

    public Optional<S> find(String id) {
        return Optional.ofNullable(strategies.get(id));
    }

    /** @return la estrategia o excepcion si no existe */
    public S require(String id) {
        return find(id).orElseThrow(() -> new IllegalArgumentException("Estrategia no registrada: " + id));
    }

    public boolean contains(String id) {
        return strategies.containsKey(id);
    }

    public Set<String> ids() {
        return Collections.unmodifiableSet(strategies.keySet());
    }

    public Collection<S> all() {
        return Collections.unmodifiableCollection(strategies.values());
    }

    /** @return estrategias que soportan el contexto (filtro con lambda) */
    public List<S> supporting(Context context) {
        return strategies.values().stream()
                .filter(s -> s.supports(context))
                .collect(Collectors.toList());
    }

    public int size() {
        return strategies.size();
    }

    public boolean isEmpty() {
        return strategies.isEmpty();
    }
}
