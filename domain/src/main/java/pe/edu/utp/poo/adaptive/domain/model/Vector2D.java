package pe.edu.utp.poo.adaptive.domain.model;

/**
 * @brief Vector inmutable de dos dimensiones.
 *
 * Se usa para posicion, velocidad, aceleracion y fuerza. Al ser un {@code record}
 * sus campos son finales: cada operacion devuelve un vector nuevo (encapsulamiento
 * por inmutabilidad).
 *
 * @param x componente horizontal
 * @param y componente vertical
 */
public record Vector2D(double x, double y) {

    /** Vector nulo (0, 0). */
    public static final Vector2D ZERO = new Vector2D(0, 0);

    /**
     * Crea un vector verificando que sus componentes sean numeros finitos.
     */
    public Vector2D {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Componentes no finitas: (" + x + ", " + y + ")");
        }
    }

    /** @return suma this + other */
    public Vector2D plus(Vector2D other) {
        return new Vector2D(x + other.x, y + other.y);
    }

    /** @return resta this - other */
    public Vector2D minus(Vector2D other) {
        return new Vector2D(x - other.x, y - other.y);
    }

    /** @return producto por escalar */
    public Vector2D times(double k) {
        return new Vector2D(x * k, y * k);
    }

    /** @return producto punto */
    public double dot(Vector2D other) {
        return x * other.x + y * other.y;
    }

    /** @return norma euclidiana al cuadrado */
    public double lengthSquared() {
        return dot(this);
    }

    /** @return norma euclidiana */
    public double length() {
        return Math.sqrt(lengthSquared());
    }

    @Override
    public String toString() {
        return String.format(java.util.Locale.ROOT, "(%.4f, %.4f)", x, y);
    }
}
