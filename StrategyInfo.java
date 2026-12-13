package pe.edu.utp.poo.adaptive.api;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @brief Metadatos de un plugin, leidos en tiempo de ejecucion con Reflection.
 *
 * Una clase sin esta anotacion no es considerada plugin por el descubridor.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface StrategyInfo {

    /** @return nombre legible (ej. "Euler explicito") */
    String name();

    /** @return lenguaje de implementacion ("Java" o "Scala") */
    String language();

    /** @return descripcion breve */
    String description() default "";

    /** @return costo relativo de computo (1 = barato) */
    int cost() default 1;
}
