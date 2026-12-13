package pe.edu.utp.poo.adaptive.launcher.gui;

import pe.edu.utp.poo.adaptive.core.engine.AdaptiveSimulator;
import pe.edu.utp.poo.adaptive.core.engine.SimulationListener;
import pe.edu.utp.poo.adaptive.core.engine.SimulationReport;
import pe.edu.utp.poo.adaptive.core.engine.StepSnapshot;
import pe.edu.utp.poo.adaptive.core.reflect.PluginDescriptor;
import pe.edu.utp.poo.adaptive.core.scenario.DefaultScenarios;
import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.domain.entity.AdaptationEvent;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.domain.entity.SimulationRun;
import pe.edu.utp.poo.adaptive.domain.rules.AdaptationRule;
import pe.edu.utp.poo.adaptive.launcher.AppContext;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @brief Pestana principal: animacion en vivo del ciclo adaptativo.
 *
 * El usuario cambia la carga de render (baja los FPS) o activa el modo
 * precision y ve como el motor cambia de plugin automaticamente.
 */
public class SimulationPanel extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext context;
    private final Runnable onRunSaved;
    private final SimulationCanvas canvas = new SimulationCanvas();
    private final JComboBox<Scenario> scenarioBox = new JComboBox<>();
    private final JButton startButton = new JButton("Iniciar");
    private final JButton resetButton = new JButton("Reiniciar");
    private final JButton saveButton = new JButton("Guardar ejecucion en BD");
    private final JCheckBox precisionBox = new JCheckBox("Modo precision (RK4 Scala)");
    private final JSlider loadSlider = new JSlider(0, 80, 0);
    private final JLabel loadLabel = new JLabel();
    private final JLabel stepLabel = Ui.bigLabel("0");
    private final JLabel fpsLabel = Ui.bigLabel("-");
    private final JLabel errorLabel = Ui.bigLabel("-");
    private final JLabel activeLabel = Ui.bigLabel("-");
    private final JLabel reasonLabel = new JLabel(" ");
    private final DefaultListModel<AdaptationRule> rulesModel = new DefaultListModel<>();
    private final JList<AdaptationRule> rulesList = new JList<>(rulesModel);
    private final DefaultListModel<PluginDescriptor> pluginsModel = new DefaultListModel<>();
    private final JList<PluginDescriptor> pluginsList = new JList<>(pluginsModel);
    private final JTextArea logArea = new JTextArea(8, 40);
    private final Timer timer = new Timer(15, e -> tick());

    private AdaptiveSimulator simulator;
    private Scenario scenario;
    private String lastRule = "";
    private long lastTickNanos;
    private long startedAtMillis;

    public SimulationPanel(AppContext context, Runnable onRunSaved) {
        super(new BorderLayout(8, 8));
        this.context = context;
        this.onRunSaved = onRunSaved;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JSplitPane center = new JSplitPane(JSplitPane.VERTICAL_SPLIT, canvas, new JScrollPane(logArea));
        center.setResizeWeight(0.78);
        add(center, BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);

        wireEvents();
        reloadScenarios();
    }

    // ------------------------------------------------------------ construccion

    private JComponent buildSidePanel() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(360, 600));

        JPanel scenarioPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        scenarioPanel.setBorder(Ui.titled("1. Entrada (escenario)"));
        scenarioPanel.add(scenarioBox);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 4));
        buttons.add(startButton);
        buttons.add(resetButton);
        scenarioPanel.add(buttons);
        scenarioPanel.add(saveButton);
        side.add(scenarioPanel);

        JPanel controls = new JPanel(new GridLayout(0, 1, 2, 2));
        controls.setBorder(Ui.titled("Condiciones (cambie en vivo)"));
        loadSlider.setMajorTickSpacing(20);
        loadSlider.setPaintTicks(true);
        loadSlider.setPaintLabels(true);
        controls.add(loadLabel);
        controls.add(loadSlider);
        controls.add(precisionBox);
        side.add(controls);

        JPanel metrics = new JPanel(new GridLayout(0, 2, 6, 2));
        metrics.setBorder(Ui.titled("2. Monitor (metricas)"));
        metrics.add(new JLabel("Paso"));
        metrics.add(stepLabel);
        metrics.add(new JLabel("FPS"));
        metrics.add(fpsLabel);
        metrics.add(new JLabel("Error de energia"));
        metrics.add(errorLabel);
        side.add(metrics);

        JPanel rules = new JPanel(new BorderLayout());
        rules.setBorder(Ui.titled("3. Adaptacion (reglas por prioridad)"));
        rulesList.setCellRenderer(new RuleRenderer());
        rulesList.setVisibleRowCount(3);
        rules.add(rulesList, BorderLayout.CENTER);
        reasonLabel.setFont(reasonLabel.getFont().deriveFont(Font.ITALIC, 12f));
        rules.add(reasonLabel, BorderLayout.SOUTH);
        side.add(rules);

        JPanel plugins = new JPanel(new BorderLayout());
        plugins.setBorder(Ui.titled("4. Plugin activo (mismo contrato)"));
        pluginsList.setCellRenderer(new PluginRenderer());
        pluginsList.setVisibleRowCount(3);
        plugins.add(activeLabel, BorderLayout.NORTH);
        plugins.add(pluginsList, BorderLayout.CENTER);
        side.add(plugins);
        side.add(Box.createVerticalGlue());

        context.system().getDescriptors().forEach(pluginsModel::addElement);
        return new JScrollPane(side);
    }

    private void wireEvents() {
        startButton.addActionListener(e -> toggle());
        resetButton.addActionListener(e -> rebuild());
        saveButton.addActionListener(e -> saveRun());
        precisionBox.addActionListener(e -> {
            if (simulator != null) {
                simulator.setPrecisionMode(precisionBox.isSelected());
                log("Usuario: modo precision " + (precisionBox.isSelected() ? "ACTIVADO" : "desactivado"));
            }
        });
        loadSlider.addChangeListener(e -> updateLoadLabel());
        scenarioBox.addActionListener(e -> {
            Object selected = scenarioBox.getSelectedItem();
            if (selected instanceof Scenario s && s != scenario) {
                scenario = s;
                rebuild();
            }
        });
        saveButton.setEnabled(context.history().isPresent());
        if (context.history().isEmpty()) {
            saveButton.setToolTipText(context.databaseStatus());
        }
    }

    // ----------------------------------------------------------------- logica

    /** Recarga la lista de escenarios (desde la BD si esta disponible). */
    public final void reloadScenarios() {
        List<Scenario> list = context.history()
                .map(h -> h.scenarios().findAll())
                .filter(l -> !l.isEmpty())
                .orElseGet(DefaultScenarios::all);
        String previous = scenario == null ? DefaultScenarios.ENERGY_ERROR : scenario.getName();
        scenarioBox.setModel(new DefaultComboBoxModel<>(list.toArray(Scenario[]::new)));
        Scenario selected = list.stream().filter(s -> s.getName().equals(previous)).findFirst()
                .orElse(list.get(0));
        scenario = selected;
        scenarioBox.setSelectedItem(selected);
        rebuild();
    }

    /** Recrea el simulador (al cambiar escenario, reiniciar o aplicar configuracion). */
    public void rebuild() {
        boolean wasRunning = timer.isRunning();
        timer.stop();
        try {
            simulator = context.system().getSimulatorFactory().create(scenario);
        } catch (AdaptiveException ex) {
            Ui.error(this, "No se pudo crear la simulacion: " + ex.getMessage());
            return;
        }
        simulator.addListener(SimulationListener.switches(this::onSwitch));
        precisionBox.setSelected(scenario.isPrecisionMode());
        loadSlider.setValue((int) Math.max(0, Math.round(scenario.getRenderCostMs() - 15)));
        rulesModel.clear();
        context.system().getSimulatorFactory().newEngine().getRules().forEach(rulesModel::addElement);
        canvas.clear(simulator.getParticle().getState().position());
        lastRule = "";
        lastTickNanos = 0;
        startedAtMillis = System.currentTimeMillis();
        refreshLabels(null);
        log("Escenario '" + scenario.getName() + "': " + scenario.getDescription()
                + " | inicia con " + simulator.getActiveStrategyId());
        if (wasRunning) {
            timer.start();
        }
    }

    private void toggle() {
        if (timer.isRunning()) {
            timer.stop();
            startButton.setText("Continuar");
        } else {
            lastTickNanos = 0;
            timer.start();
            startButton.setText("Pausar");
        }
    }

    /** Un cuadro: mide el tiempo real, simula la carga de render y ejecuta un paso. */
    private void tick() {
        long now = System.nanoTime();
        long frameNanos = lastTickNanos == 0 ? 16_000_000L : Math.max(1L, now - lastTickNanos);
        lastTickNanos = now;
        int loadMs = loadSlider.getValue();
        if (loadMs > 0) {
            try {
                Thread.sleep(loadMs); // "render pesado" simulado
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        try {
            StepSnapshot snapshot = simulator.step(frameNanos);
            canvas.addPoint(snapshot.state().position(), simulator.getActiveStrategyId());
            refreshLabels(snapshot);
            canvas.repaint();
        } catch (AdaptiveException ex) {
            timer.stop();
            Ui.error(this, "La simulacion se detuvo: " + ex.getMessage());
        }
    }

    private void onSwitch(AdaptationEvent event) {
        log(Ui.fmt("CAMBIO paso %d: %s -> %s | regla %s | %s", event.getStep(), event.getFromStrategy(),
                event.getToStrategy(), event.getRuleName(), event.getReason()));
    }

    private void refreshLabels(StepSnapshot s) {
        String active = simulator.getActiveStrategyId();
        Map<String, PluginDescriptor> byId = context.system().getDescriptors().stream()
                .collect(Collectors.toMap(PluginDescriptor::id, Function.identity()));
        PluginDescriptor d = byId.get(active);
        activeLabel.setText(d == null ? active : d.name() + " - " + d.language());
        activeLabel.setForeground(Ui.colorOf(active).darker());
        if (s == null) {
            stepLabel.setText("0");
            fpsLabel.setText("-");
            errorLabel.setText("0.00 %");
            reasonLabel.setText(" ");
        } else {
            stepLabel.setText(String.valueOf(s.step()));
            fpsLabel.setText(Ui.fmt("%.1f", s.context().fps()));
            errorLabel.setText(Ui.fmt("%.2f %%", simulator.getMonitor().currentEnergyError() * 100));
            lastRule = s.decision().ruleName();
            reasonLabel.setText("<html>" + s.decision().reason().replace("&", "&amp;")
                    .replace("<", "&lt;").replace(">", "&gt;") + "</html>");
        }
        canvas.setOverlay(Ui.fmt("%s | t = %.2f s | %s", scenario.getName(),
                simulator.getParticle().getState().time(), active));
        rulesList.repaint();
        pluginsList.repaint();
    }

    private void saveRun() {
        context.history().ifPresent(history -> {
            SimulationReport report = simulator.report(scenario.getName(),
                    System.currentTimeMillis() - startedAtMillis);
            try {
                SimulationRun run = history.saveRun(report.toEntity(scenario.getId()), report.events());
                log("Guardado en BD: ejecucion #" + run.getId() + " con " + report.events().size() + " evento(s)");
                onRunSaved.run();
            } catch (AdaptiveException ex) {
                Ui.error(this, ex.getMessage());
            }
        });
    }

    private void updateLoadLabel() {
        loadLabel.setText("Carga de render extra: " + loadSlider.getValue() + " ms/cuadro");
    }

    private void log(String line) {
        logArea.append("[" + LocalTime.now().format(TIME) + "] " + line + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    /** Detiene la animacion (al cerrar la ventana). */
    public void stop() {
        timer.stop();
    }

    // -------------------------------------------------------------- renderers

    private final class RuleRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focus) {
            AdaptationRule rule = (AdaptationRule) value;
            JLabel label = (JLabel) super.getListCellRendererComponent(list, rule.toString(), index, false, false);
            boolean hit = rule.name().equals(lastRule);
            label.setFont(label.getFont().deriveFont(hit ? Font.BOLD : Font.PLAIN));
            label.setBackground(hit ? new Color(0xD1FAE5) : list.getBackground());
            label.setText((hit ? "> " : "   ") + rule);
            return label;
        }
    }

    private final class PluginRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focus) {
            PluginDescriptor d = (PluginDescriptor) value;
            JLabel label = (JLabel) super.getListCellRendererComponent(list, d.toString(), index, false, false);
            boolean active = simulator != null && d.id().equals(simulator.getActiveStrategyId());
            label.setFont(label.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
            label.setBackground(active ? Ui.colorOf(d.id()) : list.getBackground());
            return label;
        }
    }
}
