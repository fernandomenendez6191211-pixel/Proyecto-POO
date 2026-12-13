package pe.edu.utp.poo.adaptive.domain.model;

/**
 * @brief Foto de las metricas que el Monitor entrega a las reglas y a los plugins.
 *
 * Es el parametro de {@code Strategy.supports(Context)} y de las reglas de adaptacion.
 *
 * @param step          numero de paso de la simulacion
 * @param fps           cuadros por segundo medidos (metrica 1)
 * @param energyError   error relativo de conservacion de energia, 0.05 = 5 % (metrica 2)
 * @param precisionMode true si el usuario pidio maxima precision
 */
public record Context(long step, double fps, double energyError, boolean precisionMode) {

    /** Valida rangos. */
    public Context {
        if (step < 0) {
            throw new IllegalArgumentException("step < 0");
        }
        if (fps < 0 || Double.isNaN(fps)) {
            throw new IllegalArgumentException("fps invalido");
        }
        if (energyError < 0 || Double.isNaN(energyError)) {
            throw new IllegalArgumentException("energyError invalido");
        }
    }

    /** @return error de energia expresado en porcentaje */
    public double energyErrorPercent() {
        return energyError * 100.0;
    }
}
