package pe.edu.utp.poo.adaptive.core.engine;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @brief Registro acotado de ejecucion con estadisticas calculadas con streams.
 */
public class ExecutionLog {

    private final int capacity;
    private final Deque<LogEntry> entries = new ArrayDeque<>();
    private final Map<String, Long> usage = new LinkedHashMap<>();

    /** @param capacity maximo de lineas guardadas (las mas antiguas se descartan) */
    public ExecutionLog(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity >= 1");
        }
        this.capacity = capacity;
    }

    public void add(LogEntry entry) {
        entries.addLast(entry);
        usage.merge(entry.strategyId(), 1L, Long::sum);
        while (entries.size() > capacity) {
            entries.removeFirst();
        }
    }

    /** @return copia de las lineas guardadas */
    public List<LogEntry> entries() {
        return List.copyOf(entries);
    }

    /** @return lineas que cumplen el filtro */
    public List<LogEntry> filter(Predicate<LogEntry> predicate) {
        return entries.stream().filter(predicate).toList();
    }

    /** @return pasos ejecutados por estrategia (historico completo) */
    public Map<String, Long> usageByStrategy() {
        return Map.copyOf(usage);
    }

    /** @return tiempo promedio (ns) por estrategia en la ventana guardada */
    public Map<String, Double> averageNanosByStrategy() {
        return entries.stream()
                .collect(Collectors.groupingBy(LogEntry::strategyId, LinkedHashMap::new,
                        Collectors.averagingLong(LogEntry::elapsedNanos)));
    }

    /** @return ultimas n lineas, la mas reciente primero */
    public List<LogEntry> latest(int n) {
        List<LogEntry> all = List.copyOf(entries);
        return all.subList(Math.max(0, all.size() - n), all.size()).reversed();
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
        usage.clear();
    }
}
