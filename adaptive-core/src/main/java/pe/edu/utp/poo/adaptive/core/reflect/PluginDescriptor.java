package pe.edu.utp.poo.adaptive.core.reflect;

import pe.edu.utp.poo.adaptive.api.Strategy;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;

/**
 * @brief Metadatos de un plugin cargado (leidos de {@link StrategyInfo} por Reflection).
 *
 * @param id          id de la estrategia
 * @param name        nombre legible
 * @param language    lenguaje (Java / Scala)
 * @param className   nombre completo de la clase
 * @param description descripcion
 * @param cost        costo relativo
 */
public record PluginDescriptor(String id, String name, String language, String className,
                               String description, int cost) {

    /** Construye el descriptor a partir de la instancia y su anotacion. */
    public static PluginDescriptor of(Strategy<?, ?> instance) {
        Class<?> type = instance.getClass();
        StrategyInfo info = type.getAnnotation(StrategyInfo.class);
        if (info == null) {
            throw new PluginLoadException(type.getName() + " no tiene @StrategyInfo");
        }
        return new PluginDescriptor(instance.id(), info.name(), info.language(), type.getName(),
                info.description(), info.cost());
    }

    @Override
    public String toString() {
        return id + " - " + name + " [" + language + ", costo " + cost + "]";
    }
}
