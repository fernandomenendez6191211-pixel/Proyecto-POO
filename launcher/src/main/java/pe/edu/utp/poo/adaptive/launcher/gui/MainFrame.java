package pe.edu.utp.poo.adaptive.launcher.gui;

import pe.edu.utp.poo.adaptive.launcher.AppContext;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * @brief Ventana principal Swing con cuatro pestanas.
 */
public class MainFrame extends JFrame {

    private final SimulationPanel simulationPanel;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(AppContext context) {
        super("Sistema adaptativo Java + Scala - Simulador de fisica (Proyecto final POO)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        HistoryPanel[] historyRef = new HistoryPanel[1];
        ScenarioCrudPanel[] crudRef = new ScenarioCrudPanel[1];
        simulationPanel = new SimulationPanel(context, () -> {
            if (historyRef[0] != null) {
                historyRef[0].refresh();
            }
        });
        tabs.addTab("Simulacion adaptativa", simulationPanel);

        context.history().ifPresentOrElse(history -> {
            historyRef[0] = new HistoryPanel(history);
            crudRef[0] = new ScenarioCrudPanel(context, history, () -> {
                simulationPanel.reloadScenarios();
                historyRef[0].refresh();
            });
            tabs.addTab("Escenarios (CRUD BD)", crudRef[0]);
            tabs.addTab("Historial (BD)", historyRef[0]);
        }, () -> {
            JPanel offline = new JPanel(new BorderLayout());
            offline.add(new JLabel("<html><h2>Base de datos no disponible</h2>" + context.databaseStatus()
                    + "<br><br>Revise el archivo .env (ver .env.example).</html>"), BorderLayout.NORTH);
            offline.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            tabs.addTab("Base de datos", offline);
        });
        tabs.addTab("Plugins y configuracion", new PluginsPanel(context, simulationPanel::rebuild));

        JLabel status = new JLabel(" BD: " + context.databaseStatus() + "   |   Config: " + context.configPath());
        status.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(status, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                simulationPanel.stop();
            }
        });
    }

    /** @return pestanas (usado para capturas de pantalla automaticas) */
    public JTabbedPane getTabs() {
        return tabs;
    }

    public SimulationPanel getSimulationPanel() {
        return simulationPanel;
    }
}
