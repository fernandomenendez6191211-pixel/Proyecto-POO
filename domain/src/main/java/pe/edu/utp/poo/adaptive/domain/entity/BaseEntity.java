package pe.edu.utp.poo.adaptive.domain.entity;

import pe.edu.utp.poo.adaptive.domain.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Clase abstracta base de las entidades persistentes.
 *
 * Aporta identificador, fecha de creacion, igualdad por id y un metodo plantilla
 * {@link #validate()} que delega en {@link #collectErrors(List)} (cada subclase
 * define sus propias reglas).
 */
public abstract class BaseEntity {

    private Integer id;
    private LocalDateTime createdAt;

    protected BaseEntity() {
        this.createdAt = LocalDateTime.now().withNano(0);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** @return true si la entidad aun no fue guardada */
    public boolean isNew() {
        return id == null;
    }

    /**
     * Metodo plantilla: reune errores y lanza excepcion si los hay.
     *
     * @throws ValidationException si hay datos invalidos
     */
    public final void validate() {
        List<String> errors = new ArrayList<>();
        collectErrors(errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    /** Cada entidad agrega aqui sus mensajes de error. */
    protected abstract void collectErrors(List<String> errors);

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BaseEntity other = (BaseEntity) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(getClass(), id);
    }
}
