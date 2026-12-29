package py.hotelparaguay.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.Objects;

/**
 * Habitación física del hotel (ej. 101, 102, ... 404).
 */
@Entity
@Table(name = "habitaciones")
public class Habitacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "nro_habitacion")
    private Integer nroHabitacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 30, nullable = false)
    private TipoHabitacion tipo;

    @Column(name = "piso", nullable = false)
    private int piso;

    public Habitacion() {}

    public Habitacion(Integer nroHabitacion, TipoHabitacion tipo, int piso) {
        this.nroHabitacion = nroHabitacion;
        this.tipo = tipo;
        this.piso = piso;
    }

    public Integer getNroHabitacion() { return nroHabitacion; }
    public void setNroHabitacion(Integer nroHabitacion) { this.nroHabitacion = nroHabitacion; }

    public TipoHabitacion getTipo() { return tipo; }
    public void setTipo(TipoHabitacion tipo) { this.tipo = tipo; }

    public int getPiso() { return piso; }
    public void setPiso(int piso) { this.piso = piso; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Habitacion h)) return false;
        return Objects.equals(nroHabitacion, h.nroHabitacion);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(nroHabitacion);
    }

    @Override
    public String toString() {
        return "Hab. " + nroHabitacion + "  ·  " + tipo.getDescripcion();
    }
}
