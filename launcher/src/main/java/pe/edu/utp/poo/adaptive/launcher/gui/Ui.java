package pe.edu.utp.poo.adaptive.launcher.gui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Locale;
import java.util.Map;

/**
 * @brief Utilidades visuales compartidas (colores por estrategia, formatos, dialogos).
 */
public final class Ui {

    public static final Color BACKGROUND = new Color(0x0B1D32);
    public static final Color GRID = new Color(0x24405F);
    public static final Color TEXT = new Color(0xEEF6FF);
    public static final Color EULER = new Color(0xFBBF24);
    public static final Color VERLET = new Color(0x34D399);
    public static final Color RK4 = new Color(0xA78BFA);
    public static final Color OTHER = new Color(0x22D3EE);

    private static final Map<String, Color> STRATEGY_COLORS = Map.of("euler", EULER, "verlet", VERLET, "rk4", RK4);

    private Ui() {
    }

    /** @return color asociado a la estrategia */
    public static Color colorOf(String strategyId) {
        return STRATEGY_COLORS.getOrDefault(strategyId, OTHER);
    }

    public static String fmt(String pattern, Object... values) {
        return String.format(Locale.ROOT, pattern, values);
    }

    public static Border titled(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(4, 6, 4, 6));
    }

    public static JLabel bigLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
        return label;
    }

    public static <C extends JComponent> C tooltip(C component, String text) {
        component.setToolTipText(text);
        return component;
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informacion", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
