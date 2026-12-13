package pe.edu.utp.poo.adaptive.launcher.gui;

import pe.edu.utp.poo.adaptive.core.engine.SimulationReport;
import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.domain.ValidationException;
import pe.edu.utp.poo.adaptive.domain.entity.Scenario;
import pe.edu.utp.poo.adaptive.launcher.AppContext;
import pe.edu.utp.poo.adaptive.persistence.SimulationHistoryService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * @brief Pestana CRUD de escenarios (Create, Read, Update, Delete) sobre la tabla {@code scenario}.
 */
public class ScenarioCrudPanel extends JPanel {

    private final AppContext context;
    private final SimulationHistoryService history;
    private final Runnable onChange;

    private final ListTableModel<Scenario> model = new ListTableModel<>(List.of(
            ListTableModel.column("Id", Integer.class, Scenario::getId),
            ListTableModel.column("Nombre", String.class, Scenario::getName),
            ListTableModel.column("Masa", Double.class, Scenario::getMass),
            ListTableModel.column("k", Double.class, Scenario::getStiffness),
            ListTableModel.column("dt", Double.class, Scenario::getDt),
            ListTableModel.column("Pasos", Integer.class, Scenario::getSteps),
            ListTableModel.column("Render ms", Double.class, Scenario::getRenderCostMs),
            ListTableModel.column("Precision", Boolean.class, Scenario::isPrecisionMode),
            ListTableModel.column("Inicial", String.class, Scenario::getInitialStrategy)));
    private final JTable table = new JTable(model);

    private final JTextField search = new JTextField(14);
    private final JTextField idField = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField description = new JTextField();
    private final JTextField mass = new JTextField();
    private final JTextField stiffness = new JTextField();
    private final JTextField dt = new JTextField();
    private final JTextField steps = new JTextField();
    private final JTextField renderCost = new JTextField();
    private final JCheckBox precision = new JCheckBox("Modo precision");
    private final JComboBox<String> initial;

    public ScenarioCrudPanel(AppContext context, SimulationHistoryService history, Runnable onChange) {
        super(new BorderLayout(8, 8));
        this.context = context;
        this.history = history;
        this.onChange = onChange;
        this.initial = new JComboBox<>(context.system().getRegistry().ids().toArray(String[]::new));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Buscar por nombre:"));
        top.add(search);
        JButton searchButton = new JButton("Buscar");
        JButton refresh = new JButton("Refrescar");
        top.add(searchButton);
        top.add(refresh);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), buildForm());
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        searchButton.addActionListener(e -> model.setRows(history.scenarios().search(search.getText())));
        search.addActionListener(e -> model.setRows(history.scenarios().search(search.getText())));
        refresh.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selected().ifPresent(this::fill);
            }
        });
        refresh();
        clearForm();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(Ui.titled("Escenario"));
        idField.setEditable(false);
        Object[][] rows = {
                {"Id", idField}, {"Nombre *", name}, {"Descripcion", description},
                {"Masa (kg) *", mass}, {"Constante k (N/m) *", stiffness}, {"dt (s) *", dt},
                {"Pasos *", steps}, {"Costo render (ms) *", renderCost},
                {"Estrategia inicial", initial}, {"", precision}};
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < rows.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            form.add(new JLabel((String) rows[i][0]), c);
            c.gridx = 1;
            c.weightx = 1;
            form.add((java.awt.Component) rows[i][1], c);
        }
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton nuevo = new JButton("Nuevo");
        JButton guardar = new JButton("Guardar");
        JButton eliminar = new JButton("Eliminar");
        JButton ejecutar = new JButton("Ejecutar y guardar");
        buttons.add(nuevo);
        buttons.add(guardar);
        buttons.add(eliminar);
        buttons.add(ejecutar);
        c.gridy = rows.length;
        c.gridx = 0;
        c.gridwidth = 2;
        form.add(buttons, c);
        c.gridy++;
        c.weighty = 1;
        form.add(new JLabel("<html><i>* obligatorio. Los cambios se guardan en la tabla <b>scenario</b>."
                + "</i></html>"), c);

        nuevo.addActionListener(e -> {
            table.clearSelection();
            clearForm();
        });
        guardar.addActionListener(e -> save());
        eliminar.addActionListener(e -> delete());
        ejecutar.addActionListener(e -> runSelected());
        return form;
    }

    /** Lee todas las filas (READ). */
    public final void refresh() {
        model.setRows(history.scenarios().findAll());
    }

    private java.util.Optional<Scenario> selected() {
        int row = table.getSelectedRow();
        return row < 0 ? java.util.Optional.empty() : model.rowAt(table.convertRowIndexToModel(row));
    }

    private void fill(Scenario s) {
        idField.setText(String.valueOf(s.getId()));
        name.setText(s.getName());
        description.setText(s.getDescription() == null ? "" : s.getDescription());
        mass.setText(String.valueOf(s.getMass()));
        stiffness.setText(String.valueOf(s.getStiffness()));
        dt.setText(String.valueOf(s.getDt()));
        steps.setText(String.valueOf(s.getSteps()));
        renderCost.setText(String.valueOf(s.getRenderCostMs()));
        precision.setSelected(s.isPrecisionMode());
        initial.setSelectedItem(s.getInitialStrategy());
    }

    private void clearForm() {
        idField.setText("");
        name.setText("");
        description.setText("");
        mass.setText("1.0");
        stiffness.setText("4.0");
        dt.setText("0.01");
        steps.setText("600");
        renderCost.setText("16.0");
        precision.setSelected(false);
        initial.setSelectedItem("euler");
    }

    /** Construye la entidad desde el formulario. */
    private Scenario fromForm() {
        Scenario s = new Scenario();
        if (!idField.getText().isBlank()) {
            s.setId(Integer.valueOf(idField.getText().trim()));
        }
        s.setName(name.getText().trim());
        s.setDescription(description.getText().trim());
        s.setMass(parse(mass, "Masa"));
        s.setStiffness(parse(stiffness, "Constante k"));
        s.setDt(parse(dt, "dt"));
        s.setSteps((int) parse(steps, "Pasos"));
        s.setRenderCostMs(parse(renderCost, "Costo render"));
        s.setPrecisionMode(precision.isSelected());
        s.setInitialStrategy((String) initial.getSelectedItem());
        return s;
    }

    private static double parse(JTextField field, String label) {
        try {
            return Double.parseDouble(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new ValidationException(List.of(label + " debe ser un numero"));
        }
    }

    /** CREATE o UPDATE segun haya id. */
    private void save() {
        try {
            Scenario s = fromForm();
            if (s.isNew()) {
                history.scenarios().create(s);
                Ui.info(this, "Escenario creado con id " + s.getId());
            } else if (!history.scenarios().update(s)) {
                Ui.error(this, "El escenario ya no existe");
            }
            refresh();
            onChange.run();
        } catch (ValidationException ex) {
            Ui.error(this, String.join("\n", ex.getErrors()));
        } catch (AdaptiveException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    /** DELETE con confirmacion. */
    private void delete() {
        selected().ifPresentOrElse(s -> {
            if (Ui.confirm(this, "Eliminar el escenario '" + s.getName() + "'?\n"
                    + "Sus ejecuciones quedan en el historial sin escenario asociado.")) {
                try {
                    history.scenarios().delete(s.getId());
                    refresh();
                    clearForm();
                    onChange.run();
                } catch (AdaptiveException ex) {
                    Ui.error(this, ex.getMessage());
                }
            }
        }, () -> Ui.info(this, "Seleccione un escenario de la tabla"));
    }

    /** Ejecuta el escenario seleccionado sin animacion y guarda el resultado. */
    private void runSelected() {
        selected().ifPresentOrElse(s -> {
            try {
                SimulationReport report = context.system().newScenarioRunner().run(s);
                history.saveRun(report.toEntity(s.getId()), report.events());
                onChange.run();
                StringBuilder text = new StringBuilder(report.summary()).append("\n\nCambios:\n");
                report.events().forEach(ev -> text.append("  ").append(ev).append('\n'));
                if (report.events().isEmpty()) {
                    text.append("  (ninguno)\n");
                }
                Ui.info(this, text.toString());
            } catch (AdaptiveException ex) {
                Ui.error(this, ex.getMessage());
            }
        }, () -> Ui.info(this, "Seleccione un escenario de la tabla"));
    }
}
