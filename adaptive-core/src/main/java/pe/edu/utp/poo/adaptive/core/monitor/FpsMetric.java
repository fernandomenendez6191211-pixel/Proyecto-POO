package pe.edu.utp.poo.adaptive.core.monitor;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * @brief Metrica 1: cuadros por segundo, promedio movil sobre una ventana de cuadros.
 */
public class FpsMetric extends AbstractMetric {

    private final int window;
    private final Deque<Long> frames = new ArrayDeque<>();
    private long sumNanos;

    /** @param window cantidad de cuadros del promedio movil */
    public FpsMetric(int window) {
        super("FPS", "cuadros/s");
        if (window < 1) {
            throw new IllegalArgumentException("window >= 1");
        }
        this.window = window;
    }

    /**
     * Registra la duracion de un cuadro.
     *
     * @param frameNanos duracion del cuadro en nanosegundos (&gt; 0)
     */
    public void recordFrame(long frameNanos) {
        if (frameNanos <= 0) {
            throw new IllegalArgumentException("La duracion del cuadro debe ser > 0");
        }
        frames.addLast(frameNanos);
        sumNanos += frameNanos;
        if (frames.size() > window) {
            sumNanos -= frames.removeFirst();
        }
    }

    /** @return FPS promedio; 0 si aun no hay cuadros */
    @Override
    public double value() {
        return frames.isEmpty() ? 0.0 : frames.size() * 1_000_000_000.0 / sumNanos;
    }

    @Override
    public void reset() {
        frames.clear();
        sumNanos = 0;
    }

    /** @return cuadros que hay en la ventana */
    public int samples() {
        return frames.size();
    }
}
