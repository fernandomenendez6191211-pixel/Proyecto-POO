package pe.edu.utp.poo.adaptive.launcher.gui;

import pe.edu.utp.poo.adaptive.core.config.AdaptiveConfig;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.config.RuleConfig;
import pe.edu.utp.poo.adaptive.core.reflect.PluginDescriptor;
import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.domain.rules.EnergyErrorRule;
import pe.edu.utp.poo.adaptive.domain.rules.LowFpsRule;
import pe.edu.utp.poo.adaptive.domain.rules.PrecisionModeRule;
import pe.edu.utp.poo.adaptive.launcher.AppContext;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * @brief Pestana de plugins (lo que encontro Reflection) y editor de la configuracion JSON.
 */
public class PluginsPanel extends JPanel {

    private final AppContext context;
    private final Runnable onApplied;
    private final ConfigLoader loader = new ConfigLoader();

    private final ListTableModel<PluginDescriptor> pluginsModel = new ListTableModel<>(List.of(
            ListTableModel.column("Id", String.class, PluginDescriptor::id),
            ListTableModel.column("Nombre", String.class, PluginDescriptor::name),
            ListTableModel.column("Lenguaje", String.class, PluginDescriptor::language),
            ListTableModel.column("Costo", Integer.class, PluginDescriptor::cost),
            ListTableModel.column("Clase", String.class, PluginDescriptor::className),
            ListTableModel.column("Descripcion", String.class, PluginDescriptor::description)));
    private final JTextArea rejected = new JTextArea(2, 40);
    private final JTextArea json = new JTextArea(18, 40);

    private final JCheckBox precisionOn = new JCheckBox("Regla modo-precision -> rk4");
    private final JCheckBox fpsOn = new JCheckBox("Regla fps-bajos -> euler");
    private final JCheckBox errorOn = new JCheckBox("Regla error-energia -> verlet");
    private final JSpinner minFps = new JSpinner(new SpinnerNumberModel(30.0, 1.0, 240.0, 1.0));
    private final JSpinner maxError = new JSpinner(new SpinnerNumberModel(5.0, 0.1, 99.0, 0.5));
    private final JSpinner cooldown = new JSpinner(new SpinnerNumberModel(30, 0, 10_000, 5));
    private final JSpinner fpsWindow = new JSpinner(new SpinnerNumberModel(20, 1, 600, 1));
    private final JComboBox<String> defaultStrategy;

    public PluginsPanel(AppContext context, Runnable onApplied) {
        super(new BorderLayout(8, 8));
        this.context = context;
        this.onApplied = onApplied;
        this.defaultStrategy = new JComboBox<>(context.system().getRegistry().ids().toArray(String[]::new));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable table = new JTable(pluginsModel);
        table.setRowHeight(22);
        table.setPreferredScrollableViewportSize(new Dimension(900, 3 * 22 + 4));
        table.getColumnModel().getColumn(4).setPreferredWidth(330);
        table.getColumnModel().getColumn(5).setPreferredWidth(360);
        JPanel pluginsBox = new JPanel(new BorderLayout());
        pluginsBox.setBorder(Ui.titled("Plugins descubiertos, validados y creados por Reflection"));
        pluginsBox.add(new JScrollPane(table), BorderLayout.CENTER);
        rejected.setEditable(false);
        JScrollPane rejectedScroll = new JScrollPane(rejected);
        rejectedScroll.setBorder(Ui.titled("Clases rechazadas por el validador"));
        pluginsBox.add(rejectedScroll, BorderLayout.SOUTH);

        json.setEditable(false);
        json.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane jsonScroll = new JScrollPane(json);
        jsonScroll.setBorder(Ui.titled("Configuracion actual (JSON)"));

        JPanel editorHolder = new JPanel(new BorderLayout());
        editorHolder.add(buildEditor(), BorderLayout.NORTH);
        JPanel bottom = new JPanel(new GridLayout(1, 2, 8, 0));
        bottom.add(editorHolder);
        bottom.add(jsonScroll);
        add(pluginsBox, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
        load();
    }

    private JPanel buildEditor() {
        JPanel editor = new JPanel(new GridLayout(0, 2, 6, 4));
        editor.setBorder(Ui.titled("Editar reglas y umbrales"));
        editor.add(precisionOn);
        editor.add(new JLabel(""));
        editor.add(fpsOn);
        editor.add(labeled("FPS minimos", minFps));
        editor.add(errorOn);
        editor.add(labeled("Error maximo %", maxError));
        editor.add(new JLabel("Enfriamiento (pasos)"));
        editor.add(cooldown);
        editor.add(new JLabel("Ventana FPS (cuadros)"));
        editor.add(fpsWindow);
        editor.add(new JLabel("Estrategia por defecto"));
        editor.add(defaultStrategy);
        JButton apply = new JButton("Guardar JSON y aplicar");
        JButton reload = new JButton("Descartar cambios");
        editor.add(reload);
        editor.add(apply);
        editor.add(new JLabel("<html><i>Archivo JSON:</i></html>"));
        editor.add(new JLabel(context.configPath().getFileName().toString()));
        apply.addActionListener(e -> apply());
        reload.addActionListener(e -> load());
        return editor;
    }

    private static JPanel labeled(String text, java.awt.Component component) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.add(new JLabel(text), BorderLayout.WEST);
        p.add(component, BorderLayout.CENTER);
        return p;
    }

    /** Muestra el estado actual del nucleo. */
    private void load() {
        AdaptiveConfig config = context.system().getConfig();
        pluginsModel.setRows(context.system().getDescriptors());
        StringBuilder text = new StringBuilder();
        context.system().getRejected().forEach((cls, why) -> text.append(cls).append(": ").append(why).append('\n'));
        rejected.setText(text.isEmpty() ? "(ninguna)" : text.toString());
        json.setText(loader.toJson(config));
        precisionOn.setSelected(config.rule(PrecisionModeRule.NAME).map(RuleConfig::isEnabled).orElse(false));
        fpsOn.setSelected(config.rule(LowFpsRule.NAME).map(RuleConfig::isEnabled).orElse(false));
        errorOn.setSelected(config.rule(EnergyErrorRule.NAME).map(RuleConfig::isEnabled).orElse(false));
        minFps.setValue(config.rule(LowFpsRule.NAME).map(RuleConfig::getThreshold).orElse(30.0));
        maxError.setValue(config.rule(EnergyErrorRule.NAME).map(RuleConfig::getThreshold).orElse(0.05) * 100);
        cooldown.setValue(config.getCooldownSteps());
        fpsWindow.setValue(config.getFpsWindow());
        defaultStrategy.setSelectedItem(config.getDefaultStrategy());
    }

    private void apply() {
        try {
            AdaptiveConfig copy = loader.fromJson(loader.toJson(context.system().getConfig()));
            update(copy, PrecisionModeRule.NAME, precisionOn.isSelected(), null, 30, "rk4");
            update(copy, LowFpsRule.NAME, fpsOn.isSelected(), ((Number) minFps.getValue()).doubleValue(), 20, "euler");
            update(copy, EnergyErrorRule.NAME, errorOn.isSelected(),
                    ((Number) maxError.getValue()).doubleValue() / 100.0, 10, "verlet");
            copy.setCooldownSteps(((Number) cooldown.getValue()).intValue());
            copy.setFpsWindow(((Number) fpsWindow.getValue()).intValue());
            copy.setDefaultStrategy((String) defaultStrategy.getSelectedItem());
            context.applyAndSave(copy);
            load();
            onApplied.run();
            Ui.info(this, "Configuracion guardada en\n" + context.configPath() + "\ny aplicada a la simulacion.");
        } catch (AdaptiveException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private static void update(AdaptiveConfig config, String name, boolean enabled, Double threshold,
                               int defaultPriority, String defaultTarget) {
        RuleConfig rule = config.rule(name).orElseGet(() -> {
            RuleConfig created = new RuleConfig(name, defaultPriority, defaultTarget, null);
            config.getRules().add(created);
            return created;
        });
        rule.setEnabled(enabled);
        if (threshold != null) {
            rule.setThreshold(threshold);
        }
    }
}
