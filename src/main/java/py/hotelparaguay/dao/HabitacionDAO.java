package py.hotelparaguay.dao;

import java.util.List;

import py.hotelparaguay.modelo.EstadoReserva;
import py.hotelparaguay.modelo.Habitacion;
import py.hotelparaguay.util.JPAUtil;

public class HabitacionDAO extends GenericDAO<Habitacion, Integer> {

    public HabitacionDAO() {
        super(Habitacion.class);
    }

    @Override
    public List<Habitacion> listarTodos() {
        return JPAUtil.consultar(em ->
                em.createQuery("SELECT h FROM Habitacion h ORDER BY h.nroHabitacion", Habitacion.class)
                        .getResultList());
    }

    /** Habitaciones sin una reserva ACTIVA. */
    public List<Habitacion> listarDisponibles() {
        return JPAUtil.consultar(em -> em.createQuery("""
                        SELECT h FROM Habitacion h
                        WHERE NOT EXISTS (
                            SELECT r FROM Reserva r
                            WHERE r.habitacion = h AND r.estado = :activa)
                        ORDER BY h.nroHabitacion""", Habitacion.class)
                .setParameter("activa", EstadoReserva.ACTIVA)
                .getResultList());
    }
}
