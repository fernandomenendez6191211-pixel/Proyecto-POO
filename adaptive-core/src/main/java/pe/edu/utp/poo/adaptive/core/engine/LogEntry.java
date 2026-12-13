package pe.edu.utp.poo.adaptive.core.engine;

/**
 * @brief Una linea del registro de ejecucion: que se uso, por que y cuanto tardo.
 *
 * @param step         paso
 * @param strategyId   estrategia usada
 * @param ruleName     regla que decidio
 * @param reason       motivo
 * @param fps          FPS medidos
 * @param energyError  error de energia
 * @param elapsedNanos tiempo del integrador
 */
public record LogEntry(long step, String strategyId, String ruleName, String reason,
                       double fps, double energyError, long elapsedNanos) {
}
