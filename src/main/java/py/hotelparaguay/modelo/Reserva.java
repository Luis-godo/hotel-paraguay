package py.hotelparaguay.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Reserva de una habitación por parte de un cliente.
 * <p>
 * Equivale a "ReservaHotel" de la versión original, ahora persistida con JPA y
 * relacionada con {@link Cliente} y {@link Habitacion} mediante {@code @ManyToOne}.
 */
@Entity
@Table(name = "reservas")
public class Reserva implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer idReserva;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "nro_habitacion", nullable = false)
    private Habitacion habitacion;

    /** Tarifa por noche vigente al momento de reservar (si luego cambia, la reserva no se altera). */
    @Column(name = "tarifa_noche", precision = 12, scale = 2, nullable = false)
    private BigDecimal tarifaNoche;

    @Column(name = "incluye_almuerzo", nullable = false)
    private boolean incluyeAlmuerzo;

    @Column(name = "incluye_lavanderia", nullable = false)
    private boolean incluyeLavanderia;

    @Column(name = "incluye_bold", nullable = false)
    private boolean incluyeBold;

    @Column(name = "fecha_llegada", nullable = false)
    private LocalDate fechaLlegada;

    @Column(name = "fecha_salida_prevista", nullable = false)
    private LocalDate fechaSalidaPrevista;

    /** Fecha real de salida: se completa al registrar el check-out. */
    @Column(name = "fecha_salida")
    private LocalDate fechaSalida;

    @Column(name = "cantidad_ocupantes", nullable = false)
    private int cantidadOcupantes;

    /** Importe estimado al reservar; al hacer check-out se reemplaza por el importe final. */
    @Column(name = "importe_total", precision = 12, scale = 2, nullable = false)
    private BigDecimal importeTotal = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 15, nullable = false)
    private EstadoReserva estado = EstadoReserva.ACTIVA;

    public Reserva() {}

    /** Calcula el detalle de cobro hasta la fecha de salida indicada. */
    public DetalleCobro calcularCobro(LocalDate salida) {
        return CalculadoraTarifa.calcular(tarifaNoche, cantidadOcupantes,
                incluyeAlmuerzo, incluyeLavanderia, incluyeBold, fechaLlegada, salida);
    }

    /** Servicios incluidos en texto: "Almuerzo · Lavandería". */
    public String getServiciosTexto() {
        StringBuilder sb = new StringBuilder();
        if (incluyeAlmuerzo) sb.append("Almuerzo");
        if (incluyeLavanderia) sb.append(sb.isEmpty() ? "" : " · ").append("Lavandería");
        if (incluyeBold) sb.append(sb.isEmpty() ? "" : " · ").append("Bold");
        return sb.isEmpty() ? "—" : sb.toString();
    }

    // ---------------- Getters / Setters ----------------

    public Integer getIdReserva() { return idReserva; }
    public void setIdReserva(Integer idReserva) { this.idReserva = idReserva; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Habitacion getHabitacion() { return habitacion; }
    public void setHabitacion(Habitacion habitacion) { this.habitacion = habitacion; }

    public BigDecimal getTarifaNoche() { return tarifaNoche; }
    public void setTarifaNoche(BigDecimal tarifaNoche) { this.tarifaNoche = tarifaNoche; }

    public boolean isIncluyeAlmuerzo() { return incluyeAlmuerzo; }
    public void setIncluyeAlmuerzo(boolean incluyeAlmuerzo) { this.incluyeAlmuerzo = incluyeAlmuerzo; }

    public boolean isIncluyeLavanderia() { return incluyeLavanderia; }
    public void setIncluyeLavanderia(boolean incluyeLavanderia) { this.incluyeLavanderia = incluyeLavanderia; }

    public boolean isIncluyeBold() { return incluyeBold; }
    public void setIncluyeBold(boolean incluyeBold) { this.incluyeBold = incluyeBold; }

    public LocalDate getFechaLlegada() { return fechaLlegada; }
    public void setFechaLlegada(LocalDate fechaLlegada) { this.fechaLlegada = fechaLlegada; }

    public LocalDate getFechaSalidaPrevista() { return fechaSalidaPrevista; }
    public void setFechaSalidaPrevista(LocalDate fechaSalidaPrevista) { this.fechaSalidaPrevista = fechaSalidaPrevista; }

    public LocalDate getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDate fechaSalida) { this.fechaSalida = fechaSalida; }

    public int getCantidadOcupantes() { return cantidadOcupantes; }
    public void setCantidadOcupantes(int cantidadOcupantes) { this.cantidadOcupantes = cantidadOcupantes; }

    public BigDecimal getImporteTotal() { return importeTotal; }
    public void setImporteTotal(BigDecimal importeTotal) { this.importeTotal = importeTotal; }

    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reserva r)) return false;
        return idReserva != null && idReserva.equals(r.idReserva);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idReserva);
    }

    @Override
    public String toString() {
        return "#" + idReserva + "  ·  Hab. " + habitacion.getNroHabitacion() + "  ·  " + cliente.getNombreTitular();
    }
}
