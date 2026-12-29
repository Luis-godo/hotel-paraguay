package py.hotelparaguay.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import py.hotelparaguay.modelo.EstadoReserva;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.JPAUtil;

public class ReservaDAO extends GenericDAO<Reserva, Integer> {

    private static final String BASE = "SELECT r FROM Reserva r JOIN FETCH r.cliente JOIN FETCH r.habitacion ";

    public ReservaDAO() {
        super(Reserva.class);
    }

    @Override
    public List<Reserva> listarTodos() {
        return JPAUtil.consultar(em ->
                em.createQuery(BASE + "ORDER BY r.idReserva DESC", Reserva.class).getResultList());
    }

    public List<Reserva> listarActivas() {
        return JPAUtil.consultar(em -> em.createQuery(
                        BASE + "WHERE r.estado = :e ORDER BY r.habitacion.nroHabitacion", Reserva.class)
                .setParameter("e", EstadoReserva.ACTIVA)
                .getResultList());
    }

    /** Reservas cuya fecha de llegada está entre {@code desde} y {@code hasta} (inclusive). */
    public List<Reserva> listarPorFechaLlegada(LocalDate desde, LocalDate hasta, EstadoReserva estado) {
        String jpql = BASE + "WHERE r.fechaLlegada BETWEEN :d AND :h "
                + (estado != null ? "AND r.estado = :e " : "")
                + "ORDER BY r.fechaLlegada, r.habitacion.nroHabitacion";
        return JPAUtil.consultar(em -> {
            var q = em.createQuery(jpql, Reserva.class)
                    .setParameter("d", desde)
                    .setParameter("h", hasta);
            if (estado != null) {
                q.setParameter("e", estado);
            }
            return q.getResultList();
        });
    }

    public List<Reserva> ultimas(int cantidad) {
        return JPAUtil.consultar(em -> em.createQuery(BASE + "ORDER BY r.idReserva DESC", Reserva.class)
                .setMaxResults(cantidad)
                .getResultList());
    }

    public boolean habitacionOcupada(Integer nroHabitacion) {
        return JPAUtil.consultar(em -> em.createQuery("""
                        SELECT COUNT(r) FROM Reserva r
                        WHERE r.habitacion.nroHabitacion = :n AND r.estado = :e""", Long.class)
                .setParameter("n", nroHabitacion)
                .setParameter("e", EstadoReserva.ACTIVA)
                .getSingleResult()) > 0;
    }

    public long contarPorCliente(Integer idCliente) {
        return JPAUtil.consultar(em -> em.createQuery(
                        "SELECT COUNT(r) FROM Reserva r WHERE r.cliente.idCliente = :id", Long.class)
                .setParameter("id", idCliente)
                .getSingleResult());
    }

    public long contarActivas() {
        return JPAUtil.consultar(em -> em.createQuery(
                        "SELECT COUNT(r) FROM Reserva r WHERE r.estado = :e", Long.class)
                .setParameter("e", EstadoReserva.ACTIVA)
                .getSingleResult());
    }

    /** Suma de importes de reservas finalizadas con salida en el rango indicado. */
    public BigDecimal ingresosEntre(LocalDate desde, LocalDate hasta) {
        BigDecimal total = JPAUtil.consultar(em -> em.createQuery("""
                        SELECT SUM(r.importeTotal) FROM Reserva r
                        WHERE r.estado = :e AND r.fechaSalida BETWEEN :d AND :h""", BigDecimal.class)
                .setParameter("e", EstadoReserva.FINALIZADA)
                .setParameter("d", desde)
                .setParameter("h", hasta)
                .getSingleResult());
        return total == null ? BigDecimal.ZERO : total;
    }
}
