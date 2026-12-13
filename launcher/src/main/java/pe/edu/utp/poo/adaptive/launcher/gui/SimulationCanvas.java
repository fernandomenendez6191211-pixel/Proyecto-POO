package pe.edu.utp.poo.adaptive.launcher.gui;

import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * @brief Lienzo que dibuja la particula, el resorte, la orbita exacta y la
 *        trayectoria coloreada segun el integrador que produjo cada punto.
 */
public class SimulationCanvas extends JPanel {

    private record TrailPoint(Vector2D position, String strategyId) {
    }

    private static final int MAX_TRAIL = 900;
    private final Deque<TrailPoint> trail = new ArrayDeque<>();
    private Vector2D position = new Vector2D(1, 0);
    private String activeStrategy = "";
    private String overlay = "";

    public SimulationCanvas() {
        setBackground(Ui.BACKGROUND);
        setPreferredSize(new Dimension(620, 560));
    }

    /** Agrega un punto nuevo a la trayectoria. */
    public void addPoint(Vector2D p, String strategyId) {
        position = p;
        activeStrategy = strategyId;
        trail.addLast(new TrailPoint(p, strategyId));
        while (trail.size() > MAX_TRAIL) {
            trail.removeFirst();
        }
    }

    /** Borra la trayectoria. */
    public void clear(Vector2D start) {
        trail.clear();
        position = start;
        repaint();
    }

    /** Texto que se muestra en la esquina superior. */
    public void setOverlay(String overlay) {
        this.overlay = overlay;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        double cx = w / 2.0;
        double cy = h / 2.0;
        double scale = Math.min(w, h) * 0.30; // radio 1 = 30 % del lado menor

        // ejes
        g2.setColor(Ui.GRID);
        g2.draw(new Line2D.Double(0, cy, w, cy));
        g2.draw(new Line2D.Double(cx, 0, cx, h));

        // orbita exacta (circulo de radio 1)
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                new float[]{6f, 6f}, 0f));
        g2.setColor(new Color(0x9FB1C9));
        g2.draw(new Ellipse2D.Double(cx - scale, cy - scale, 2 * scale, 2 * scale));

        // trayectoria
        g2.setStroke(new BasicStroke(2f));
        TrailPoint previous = null;
        for (TrailPoint p : trail) {
            if (previous != null) {
                g2.setColor(Ui.colorOf(p.strategyId()));
                g2.draw(new Line2D.Double(cx + previous.position().x() * scale, cy - previous.position().y() * scale,
                        cx + p.position().x() * scale, cy - p.position().y() * scale));
            }
            previous = p;
        }

        // resorte y particula
        double px = cx + position.x() * scale;
        double py = cy - position.y() * scale;
        g2.setColor(new Color(0x3B82F6));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Line2D.Double(cx, cy, px, py));
        g2.setColor(Ui.colorOf(activeStrategy));
        g2.fill(new Ellipse2D.Double(px - 9, py - 9, 18, 18));
        g2.setColor(Ui.TEXT);
        g2.fill(new Ellipse2D.Double(cx - 4, cy - 4, 8, 8));

        // leyenda
        g2.setFont(getFont().deriveFont(13f));
        drawLegend(g2, 12, h - 62, Ui.EULER, "Euler (Java)");
        drawLegend(g2, 12, h - 42, Ui.VERLET, "Verlet (Java)");
        drawLegend(g2, 12, h - 22, Ui.RK4, "Runge-Kutta 4 (Scala)");
        g2.setColor(Ui.TEXT);
        g2.drawString("Linea punteada = solucion exacta", w - 230, h - 22);
        if (!overlay.isEmpty()) {
            g2.setFont(getFont().deriveFont(15f));
            g2.drawString(overlay, 12, 24);
        }
        g2.dispose();
    }

    private static void drawLegend(Graphics2D g2, int x, int y, Color color, String text) {
        g2.setColor(color);
        g2.fillRect(x, y - 10, 22, 6);
        g2.setColor(Ui.TEXT);
        g2.drawString(text, x + 30, y - 3);
    }
}
