package pe.edu.utp.poo.adaptive.domain.model;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * @brief Particula simulada: composicion de un {@link PhysicsState} y su trayectoria.
 *
 * Encapsula el estado mutable de la simulacion: solo se modifica mediante
 * {@link #advanceTo(PhysicsState)}, que tambien guarda la trayectoria reciente
 * en una cola acotada.
 */
public class Particle {

    private final String name;
    private final int maxTrail;
    private final Deque<Vector2D> trail = new ArrayDeque<>();
    private PhysicsState state;

    /**
     * @param name     nombre visible
     * @param initial  estado inicial
     * @param maxTrail cantidad maxima de puntos de trayectoria guardados
     */
    public Particle(String name, PhysicsState initial, int maxTrail) {
        this.name = Objects.requireNonNull(name, "name");
        this.state = Objects.requireNonNull(initial, "initial");
        if (maxTrail < 1) {
            throw new IllegalArgumentException("maxTrail debe ser >= 1");
        }
        this.maxTrail = maxTrail;
        trail.addLast(initial.position());
    }

    /** Avanza la particula al nuevo estado y registra la posicion. */
    public void advanceTo(PhysicsState next) {
        this.state = Objects.requireNonNull(next, "next");
        trail.addLast(next.position());
        while (trail.size() > maxTrail) {
            trail.removeFirst();
        }
    }

    public String getName() {
        return name;
    }

    public PhysicsState getState() {
        return state;
    }

    /** @return copia inmodificable de la trayectoria (mas antigua primero) */
    public List<Vector2D> getTrail() {
        return Collections.unmodifiableList(List.copyOf(trail));
    }
}
