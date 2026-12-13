package pe.edu.utp.poo.adaptive.core.engine;

import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;

import java.util.function.Consumer;

/**
 * @brief Observador de la simulacion (patron Observer). La GUI y la consola lo usan.
 */
public interface SimulationListener {

    /** Se llama despues de cada paso. */
    default void onStep(StepSnapshot snapshot) {
    }

    /** Se llama cuando el motor cambia de componente. */
    default void onSwitch(AdaptationEvent event) {
    }

    /** Crea un observador de pasos a partir de una lambda. */
    static SimulationListener steps(Consumer<StepSnapshot> consumer) {
        return new SimulationListener() {
            @Override
            public void onStep(StepSnapshot snapshot) {
                consumer.accept(snapshot);
            }
        };
    }

    /** Crea un observador de cambios a partir de una lambda. */
    static SimulationListener switches(Consumer<AdaptationEvent> consumer) {
        return new SimulationListener() {
            @Override
            public void onSwitch(AdaptationEvent event) {
                consumer.accept(event);
            }
        };
    }
}
