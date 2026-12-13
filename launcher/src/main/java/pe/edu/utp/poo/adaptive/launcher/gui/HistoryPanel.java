package pe.edu.utp.poo.adaptive.launcher.gui;

import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.persistence.SimulationHistoryService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * @brief Pestana de historial: ejecuciones guardadas y sus eventos de adaptacion.
 */
public class HistoryPanel extends JPanel {

    private final SimulationHistoryService history;
    private final ListTableModel<SimulationRun> runsModel = new ListTableModel<>(List.of(
            ListTableModel.column("Id", Integer.class, SimulationRun::getId),
            ListTableModel.column("Fecha", String.class, r -> String.valueOf(r.getCreatedAt()).replace('T', ' ')),
            ListTableModel.column("Escenario", String.class, SimulationRun::getScenarioName),
            ListTableModel.column("Inicial", String.class, SimulationRun::getInitialStrategy),
            ListTableModel.column("Final", String.class, SimulationRun::getFinalStrategy),
            ListTableModel.column("Pasos", Integer.class, SimulationRun::getSteps),
            ListTableModel.column("Cambios", Integer.class, SimulationRun::getSwitches),
            ListTableModel.column("FPS prom.", String.class, r -> Ui.fmt("%.1f", r.getAvgFps())),
            ListTableModel.column("Error max %", String.class, r -> Ui.fmt("%.3f", r.getMaxEnergyError() * 100))));
    private final ListTableModel<AdaptationEvent> eventsModel = new ListTableModel<>(List.of(
            ListTableModel.column("Paso", Long.class, AdaptationEvent::getStep),
            ListTableModel.column("De", String.class, AdaptationEvent::getFromStrategy),
            ListTableModel.column("A", String.class, AdaptationEvent::getToStrategy),
            ListTableModel.column("Regla", String.class, AdaptationEvent::getRuleName),
            ListTableModel.column("Motivo", String.class, AdaptationEvent::getReason),
            ListTableModel.column("FPS", String.class, e -> Ui.fmt("%.1f", e.getFps())),
            ListTableModel.column("Error %", String.class, e -> Ui.fmt("%.2f", e.getEnergyError() * 100))));
    private final JTable runsTable = new JTable(runsModel);
    private final JLabel stats = new JLabel(" ");

    public HistoryPanel(SimulationHistoryService history) {
        super(new BorderLayout(8, 8));
        this.history = history;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refresh = new JButton("Refrescar");
        JButton delete = new JButton("Eliminar ejecucion");
        top.add(refresh);
        top.add(delete);
        top.add(stats);
        add(top, BorderLayout.NORTH);

        runsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        runsTable.setRowHeight(22);
        JTable eventsTable = new JTable(eventsModel);
        eventsTable.setRowHeight(22);
        JScrollPane runsScroll = new JScrollPane(runsTable);
        runsScroll.setBorder(Ui.titled("Ejecuciones (simulation_run)"));
        JScrollPane eventsScroll = new JScrollPane(eventsTable);
        eventsScroll.setBorder(Ui.titled("Eventos de adaptacion de la ejecucion seleccionada (adaptation_event)"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, runsScroll, eventsScroll);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        refresh.addActionListener(e -> refresh());
        delete.addActionListener(e -> deleteSelected());
        runsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selected().ifPresentOrElse(r -> eventsModel.setRows(history.events().findByRun(r.getId())),
                        () -> eventsModel.setRows(List.of()));
            }
        });
        refresh();
    }

    /** Recarga ejecuciones y estadisticas. */
    public final void refresh() {
        runsModel.setRows(history.runs().findLatest(500));
        eventsModel.setRows(List.of());
        stats.setText("Total: " + history.runs().count() + " ejecuciones, " + history.events().count()
                + " eventos | por estrategia final: " + history.runsByFinalStrategy());
    }

    private java.util.Optional<SimulationRun> selected() {
        int row = runsTable.getSelectedRow();
        return row < 0 ? java.util.Optional.empty() : runsModel.rowAt(runsTable.convertRowIndexToModel(row));
    }

    private void deleteSelected() {
        selected().ifPresentOrElse(r -> {
            if (Ui.confirm(this, "Eliminar la ejecucion #" + r.getId() + " y sus eventos?")) {
                try {
                    history.deleteRun(r.getId());
                    refresh();
                } catch (AdaptiveException ex) {
                    Ui.error(this, ex.getMessage());
                }
            }
        }, () -> Ui.info(this, "Seleccione una ejecucion"));
    }
}
