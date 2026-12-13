package pe.edu.utp.poo.adaptive.core.reflect;

import pe.edu.utp.poo.adaptive.api.StrategyInfo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @brief Descubre plugins con Reflection.
 *
 * Dos fuentes: (1) nombres de clase explicitos de la configuracion y
 * (2) escaneo de paquetes del classpath (carpetas {@code target/classes} o JAR).
 * Solo se consideran clases anotadas con {@link StrategyInfo}.
 */
public class PluginDiscovery {

    private final ClassLoader classLoader;

    public PluginDiscovery() {
        this(Thread.currentThread().getContextClassLoader());
    }

    public PluginDiscovery(ClassLoader classLoader) {
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader");
    }

    /**
     * Carga una clase por nombre sin inicializarla.
     *
     * @param className nombre completo
     * @return la clase
     * @throws PluginLoadException si no existe
     */
    public Class<?> loadClass(String className) {
        try {
            return Class.forName(className, false, classLoader);
        } catch (ClassNotFoundException | LinkageError ex) {
            throw new PluginLoadException("Clase no encontrada: " + className, ex);
        }
    }

    /**
     * Escanea los paquetes y devuelve los nombres de clases candidatas (anotadas).
     *
     * @param packages paquetes base (incluye subpaquetes)
     * @return nombres de clase, sin duplicados y ordenados
     */
    public List<String> scanPackages(Collection<String> packages) {
        return packages.stream()
                .flatMap(this::classNamesIn)
                .distinct()
                .sorted()
                .filter(this::isAnnotatedPlugin)
                .collect(Collectors.toList());
    }

    /**
     * Une los nombres explicitos con los escaneados (sin duplicados, conserva el orden).
     */
    public Set<String> discover(Collection<String> explicitClasses, Collection<String> packages) {
        Set<String> all = new LinkedHashSet<>(explicitClasses);
        all.addAll(scanPackages(packages));
        return all;
    }

    private boolean isAnnotatedPlugin(String className) {
        return tryLoad(className)
                .map(c -> c.isAnnotationPresent(StrategyInfo.class))
                .orElse(false);
    }

    private Optional<Class<?>> tryLoad(String className) {
        try {
            return Optional.of(Class.forName(className, false, classLoader));
        } catch (ClassNotFoundException | LinkageError ex) {
            return Optional.empty();
        }
    }

    private Stream<String> classNamesIn(String packageName) {
        String path = packageName.replace('.', '/');
        try {
            Enumeration<URL> resources = classLoader.getResources(path);
            Set<String> names = new LinkedHashSet<>();
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                names.addAll(classNamesAt(url, packageName, path));
            }
            return names.stream();
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo escanear " + packageName, ex);
        }
    }

    private Set<String> classNamesAt(URL url, String packageName, String path) throws IOException {
        if ("file".equals(url.getProtocol())) {
            return fromDirectory(toPath(url), packageName);
        }
        URLConnection connection = url.openConnection();
        if (connection instanceof JarURLConnection jarConnection) {
            jarConnection.setUseCaches(false);
            try (JarFile jar = jarConnection.getJarFile()) {
                return fromJar(jar, path);
            }
        }
        return Set.of();
    }

    private static Path toPath(URL url) {
        try {
            return Paths.get(url.toURI());
        } catch (URISyntaxException ex) {
            throw new PluginLoadException("URL invalida: " + url, ex);
        }
    }

    private static Set<String> fromDirectory(Path root, String packageName) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files
                    .filter(p -> p.toString().endsWith(".class"))
                    .map(root::relativize)
                    .map(rel -> packageName + "." + rel.toString()
                            .replace('\\', '.').replace('/', '.')
                            .replaceAll("\\.class$", ""))
                    .filter(PluginDiscovery::isTopLevel)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
    }

    private static Set<String> fromJar(JarFile jar, String path) {
        return jar.stream()
                .map(JarEntry::getName)
                .filter(n -> n.startsWith(path + "/") && n.endsWith(".class"))
                .map(n -> n.substring(0, n.length() - ".class".length()).replace('/', '.'))
                .filter(PluginDiscovery::isTopLevel)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /** Descarta clases internas, anonimas y objetos companion de Scala (contienen '$'). */
    private static boolean isTopLevel(String className) {
        return !className.contains("$") && !className.endsWith("package-info")
                && !className.endsWith("module-info");
    }
}
