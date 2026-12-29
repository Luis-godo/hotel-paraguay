package py.hotelparaguay.controlador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import py.hotelparaguay.dao.HabitacionDAO;
import py.hotelparaguay.dao.ReservaDAO;
import py.hotelparaguay.modelo.DetalleCobro;
import py.hotelparaguay.modelo.EstadoReserva;
import py.hotelparaguay.modelo.Habitacion;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.JPAUtil;

/**
 * Reglas de negocio de reservas: registro, salida (check-out), cancelación y consultas.
 */
public class ReservaController {

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final HabitacionDAO habitacionDAO = new HabitacionDAO();

    public List<Habitacion> habitaciones() {
        return habitacionDAO.listarTodos();
    }

    public List<Habitacion> habitacionesDisponibles() {
        return habitacionDAO.listarDisponibles();
    }

    public List<Reserva> activas() {
        return reservaDAO.listarActivas();
    }

    public List<Reserva> ultimas(int n) {
        return reservaDAO.ultimas(n);
    }

    public List<Reserva> porFechaLlegada(LocalDate desde, LocalDate hasta, EstadoReserva estado) {
        if (desde == null || hasta == null) {
            throw new ValidacionException("Ingrese un rango de fechas válido (dd/mm/aaaa).");
        }
        if (hasta.isBefore(desde)) {
            throw new ValidacionException("La fecha 'hasta' no puede ser anterior a 'desde'.");
        }
        return reservaDAO.listarPorFechaLlegada(desde, hasta, estado);
    }

    /** Registra una nueva reserva validando reglas de negocio. */
    public Reserva registrar(Reserva r) {
        if (r.getCliente() == null) {
            throw new ValidacionException("cliente", "Seleccione el cliente titular de la reserva.");
        }
        if (r.getHabitacion() == null) {
            throw new ValidacionException("habitacion", "Seleccione una habitación.");
        }
        if (r.getFechaLlegada() == null) {
            throw new ValidacionException("llegada", "Ingrese una fecha de llegada válida (dd/mm/aaaa).");
        }
        if (r.getFechaLlegada().isBefore(LocalDate.now().minusDays(1))) {
            throw new ValidacionException("llegada", "La fecha de llegada no puede estar en el pasado.");
        }
        if (r.getFechaSalidaPrevista() == null) {
            throw new ValidacionException("salida", "Ingrese una fecha de salida prevista válida (dd/mm/aaaa).");
        }
        if (!r.getFechaSalidaPrevista().isAfter(r.getFechaLlegada())) {
            throw new ValidacionException("salida", "La salida prevista debe ser posterior a la llegada.");
        }
        int capacidad = r.getHabitacion().getTipo().getCapacidadMaxima();
        if (r.getCantidadOcupantes() < 1 || r.getCantidadOcupantes() > capacidad) {
            throw new ValidacionException("ocupantes", "La habitación " + r.getHabitacion().getNroHabitacion()
                    + " admite de 1 a " + capacidad + " ocupantes.");
        }

        // Verificación + inserción en la MISMA transacción para evitar doble reserva
        return JPAUtil.enTransaccion(em -> {
            Long activas = em.createQuery("""
                            SELECT COUNT(x) FROM Reserva x
                            WHERE x.habitacion.nroHabitacion = :n AND x.estado = :e""", Long.class)
                    .setParameter("n", r.getHabitacion().getNroHabitacion())
                    .setParameter("e", EstadoReserva.ACTIVA)
                    .getSingleResult();
            if (activas > 0) {
                throw new ValidacionException("habitacion",
                        "La habitación " + r.getHabitacion().getNroHabitacion() + " ya está ocupada.");
            }
            r.setTarifaNoche(r.getHabitacion().getTipo().getTarifaNoche());
            r.setEstado(EstadoReserva.ACTIVA);
            r.setImporteTotal(r.calcularCobro(r.getFechaSalidaPrevista()).total());
            em.persist(r);
            return r;
        });
    }

    /** Vista previa del cobro (sin grabar). */
    public DetalleCobro previsualizarSalida(Reserva r, LocalDate salida) {
        validarSalida(r, salida);
        return r.calcularCobro(salida);
    }

    /** Registra la salida (check-out): fija fecha real, calcula el importe final y libera la habitación. */
    public Reserva registrarSalida(Reserva r, LocalDate salida) {
        validarSalida(r, salida);
        return JPAUtil.enTransaccion(em -> {
            Reserva gestionada = em.find(Reserva.class, r.getIdReserva());
            if (gestionada == null || gestionada.getEstado() != EstadoReserva.ACTIVA) {
                throw new ValidacionException("La reserva ya no está activa.");
            }
            gestionada.setFechaSalida(salida);
            gestionada.setImporteTotal(gestionada.calcularCobro(salida).total());
            gestionada.setEstado(EstadoReserva.FINALIZADA);
            return gestionada;
        });
    }

    public void cancelar(Reserva r) {
        JPAUtil.ejecutarEnTransaccion(em -> {
            Reserva gestionada = em.find(Reserva.class, r.getIdReserva());
            if (gestionada == null || gestionada.getEstado() != EstadoReserva.ACTIVA) {
                throw new ValidacionException("Solo se pueden cancelar reservas activas.");
            }
            gestionada.setEstado(EstadoReserva.CANCELADA);
            gestionada.setImporteTotal(BigDecimal.ZERO);
        });
    }

    private void validarSalida(Reserva r, LocalDate salida) {
        if (r == null) {
            throw new ValidacionException("reserva", "Seleccione la reserva a cerrar.");
        }
        if (salida == null) {
            throw new ValidacionException("salida", "Ingrese una fecha de salida válida (dd/mm/aaaa).");
        }
        if (salida.isBefore(r.getFechaLlegada())) {
            throw new ValidacionException("salida", "La salida no puede ser anterior a la llegada ("
                    + py.hotelparaguay.util.Formato.fecha(r.getFechaLlegada()) + ").");
        }
    }

    // ---------------- Indicadores para el panel de inicio ----------------

    public long cantidadActivas() {
        return reservaDAO.contarActivas();
    }

    public BigDecimal ingresosDelMes() {
        LocalDate hoy = LocalDate.now();
        return reservaDAO.ingresosEntre(hoy.withDayOfMonth(1), hoy.withDayOfMonth(hoy.lengthOfMonth()));
    }
}
