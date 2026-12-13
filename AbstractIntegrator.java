package pe.edu.utp.poo.adaptive.api;

import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @brief Clase abstracta base de los integradores (patron Template Method).
 *
 * {@link #execute(StepRequest)} es final: mide el tiempo, cuenta ejecuciones,
 * valida el resultado y convierte las excepciones en un {@link Result} fallido.
 * Cada subclase (Java o Scala) solo implementa {@link #nextState}.
 */
public abstract class AbstractIntegrator implements PhysicsIntegrator {

    private final String id;
    private final AtomicLong executions = new AtomicLong();
    private final AtomicLong totalNanos = new AtomicLong();

    protected AbstractIntegrator(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El integrador necesita un id");
        }
        this.id = id;
    }

    @Override
    public final String id() {
        return id;
    }

    /** Por defecto un integrador funciona en cualquier contexto. */
    @Override
    public boolean supports(Context c) {
        return true;
    }

    @Override
    public final Result<PhysicsState> execute(StepRequest request) {
        Objects.requireNonNull(request, "request");
        long start = System.nanoTime();
        try {
            PhysicsState next = nextState(request.current(), request.input());
            long elapsed = System.nanoTime() - start;
            record(elapsed);
            if (next == null) {
                return Result.failure(id, elapsed, "El integrador devolvio null");
            }
            return Result.ok(next, id, elapsed);
        } catch (RuntimeException ex) {
            long elapsed = System.nanoTime() - start;
            record(elapsed);
            return Result.failure(id, elapsed, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void record(long elapsed) {
        executions.incrementAndGet();
        totalNanos.addAndGet(elapsed);
    }

    /** @return cuantas veces se ejecuto este integrador */
    public long getExecutions() {
        return executions.get();
    }

    /** @return tiempo promedio por paso en nanosegundos */
    public double getAverageNanos() {
        long n = executions.get();
        return n == 0 ? 0.0 : (double) totalNanos.get() / n;
    }

    /** Utilidad para subclases: estado en t + dt. */
    protected static PhysicsState advance(PhysicsState current, PhysicsInput input,
                                          Vector2D position, Vector2D velocity) {
        return new PhysicsState(position, velocity, current.time() + input.dt());
    }

    @Override
    public String toString() {
        StrategyInfo info = getClass().getAnnotation(StrategyInfo.class);
        return info == null ? id : info.name() + " (" + info.language() + ")";
    }
}
