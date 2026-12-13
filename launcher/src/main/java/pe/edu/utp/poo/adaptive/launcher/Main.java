package pe.edu.utp.poo.adaptive.launcher;

import pe.edu.utp.poo.adaptive.domain.AdaptiveException;
import pe.edu.utp.poo.adaptive.launcher.gui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * @brief Punto de entrada.
 *
 * Uso:
 * <pre>
 *   java -jar adaptive-system-app.jar             (interfaz grafica)
 *   java -jar adaptive-system-app.jar --console   (tres escenarios en consola)
 *   opciones: --config=ruta.json  --no-db  --help
 * </pre>
 */
public final class Main {

    private Main() {
    }

    /** Opciones de linea de comandos ya interpretadas. */
    record Options(boolean console, boolean help, boolean useDatabase, Path config) {

        static Options parse(String... args) {
            List<String> list = Arrays.asList(args == null ? new String[0] : args);
            Path config = list.stream()
                    .filter(a -> a.startsWith("--config="))
                    .map(a -> Path.of(a.substring("--config=".length())))
                    .findFirst()
                    .orElse(null);
            boolean console = list.contains("--console") || GraphicsEnvironment.isHeadless();
            return new Options(console, list.contains("--help"), !list.contains("--no-db"), config);
        }
    }

    public static void main(String[] args) {
        Options options = Options.parse(args);
        if (options.help()) {
            System.out.println("Uso: [--console] [--config=archivo.json] [--no-db] [--help]");
            return;
        }
        try {
            AppContext context = AppContext.start(options.config(), options.useDatabase());
            if (options.console()) {
                int code = new ConsoleApp(context, System.out).run();
                if (code != 0) {
                    System.exit(code);
                }
            } else {
                SwingUtilities.invokeLater(() -> {
                    setLookAndFeel();
                    new MainFrame(context).setVisible(true);
                });
            }
        } catch (AdaptiveException ex) {
            System.err.println("No se pudo iniciar: " + ex.getMessage());
            System.exit(2);
        }
    }

    private static void setLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            // se queda el look and feel por defecto
        }
    }
}
