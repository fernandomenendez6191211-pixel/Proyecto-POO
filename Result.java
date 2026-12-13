package pe.edu.utp.poo.adaptive.api;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * @brief Resultado generico de ejecutar una {@link Strategy}.
 *
 * @param value        valor producido (null si fallo)
 * @param strategyId   estrategia que lo produjo
 * @param elapsedNanos tiempo de ejecucion en nanosegundos
 * @param success      true si termino bien
 * @param message      mensaje (error o "ok")
 * @tparam O tipo del valor
 */
public record Result<O>(O value, String strategyId, long elapsedNanos, boolean success, String message) {

    public Result {
        Objects.requireNonNull(strategyId, "strategyId");
        if (elapsedNanos < 0) {
            throw new IllegalArgumentException("elapsedNanos < 0");
        }
        message = message == null ? "" : message;
    }

    /** Fabrica de resultado exitoso. */
    public static <O> Result<O> ok(O value, String strategyId, long elapsedNanos) {
        return new Result<>(Objects.requireNonNull(value, "value"), strategyId, elapsedNanos, true, "ok");
    }

    /** Fabrica de resultado fallido. */
    public static <O> Result<O> failure(String strategyId, long elapsedNanos, String message) {
        return new Result<>(null, strategyId, elapsedNanos, false, message);
    }

    /** @return el valor como Optional (vacio si fallo) */
    public Optional<O> asOptional() {
        return Optional.ofNullable(value);
    }

    /**
     * Transforma el valor conservando los metadatos (funtor).
     *
     * @param mapper funcion de transformacion
     * @param <R>    nuevo tipo
     * @return nuevo resultado
     */
    public <R> Result<R> map(Function<? super O, ? extends R> mapper) {
        return success
                ? new Result<>(mapper.apply(value), strategyId, elapsedNanos, true, message)
                : new Result<>(null, strategyId, elapsedNanos, false, message);
    }
}
