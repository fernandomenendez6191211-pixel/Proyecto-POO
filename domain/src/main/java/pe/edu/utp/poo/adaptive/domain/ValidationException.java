package pe.edu.utp.poo.adaptive.domain;

import java.util.List;

/**
 * @brief Se lanza cuando una entidad no cumple sus reglas de negocio.
 */
public class ValidationException extends AdaptiveException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super("Datos invalidos: " + String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    /** @return lista inmodificable de errores encontrados */
    public List<String> getErrors() {
        return errors;
    }
}
