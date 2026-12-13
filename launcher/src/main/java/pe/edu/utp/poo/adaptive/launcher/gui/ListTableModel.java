package pe.edu.utp.poo.adaptive.launcher.gui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * @brief Modelo de tabla Swing generico: las columnas se definen con lambdas.
 *
 * <pre>
 * new ListTableModel&lt;Scenario&gt;(List.of(
 *     ListTableModel.column("Nombre", String.class, Scenario::getName), ...));
 * </pre>
 *
 * @tparam T tipo de cada fila
 */
public class ListTableModel<T> extends AbstractTableModel {

    /**
     * Definicion de una columna.
     *
     * @param title  encabezado
     * @param type   clase de los valores (para el renderizado)
     * @param getter extrae el valor de la fila
     * @tparam T tipo de la fila
     */
    public record Column<T>(String title, Class<?> type, Function<T, Object> getter) {
    }

    private final List<Column<T>> columns;
    private final List<T> rows = new ArrayList<>();

    public ListTableModel(List<Column<T>> columns) {
        this.columns = List.copyOf(columns);
    }

    /** Atajo para crear columnas con inferencia de tipos. */
    public static <T> Column<T> column(String title, Class<?> type, Function<T, Object> getter) {
        return new Column<>(title, type, getter);
    }

    /** Reemplaza todas las filas. */
    public void setRows(List<? extends T> newRows) {
        rows.clear();
        rows.addAll(newRows);
        fireTableDataChanged();
    }

    /** @return fila en la posicion del modelo */
    public Optional<T> rowAt(int modelIndex) {
        return modelIndex >= 0 && modelIndex < rows.size() ? Optional.of(rows.get(modelIndex)) : Optional.empty();
    }

    public List<T> rows() {
        return List.copyOf(rows);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).title();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).type();
    }

    @Override
    public Object getValueAt(int row, int column) {
        return columns.get(column).getter().apply(rows.get(row));
    }
}
