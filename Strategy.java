package pe.edu.utp.poo.adaptive.api;

import pe.edu.utp.poo.adaptive.domain.model.Context;

/**
 * @brief Contrato minimo de un componente intercambiable (exigido por la consigna).
 *
 * El nucleo adaptativo solo conoce esta interfaz, nunca una clase concreta.
 *
 * @tparam I tipo de entrada
 * @tparam O tipo de salida
 */
public interface Strategy<I, O> {

    /** @return identificador unico y estable del componente (ej. "euler") */
    String id();

    /**
     * Indica si el componente puede trabajar bajo las condiciones actuales.
     *
     * @param c metricas actuales
     * @return true si puede ejecutarse
     */
    boolean supports(Context c);

    /**
     * Ejecuta el componente.
     *
     * @param input entrada
     * @return resultado con el valor y metadatos de ejecucion
     */
    Result<O> execute(I input);
}
