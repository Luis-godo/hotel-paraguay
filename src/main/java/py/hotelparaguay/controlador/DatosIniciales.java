package py.hotelparaguay.controlador;

import java.time.LocalDate;

import py.hotelparaguay.config.ModoBaseDatos;
import py.hotelparaguay.dao.ClienteDAO;
import py.hotelparaguay.dao.HabitacionDAO;
import py.hotelparaguay.modelo.Cliente;
import py.hotelparaguay.modelo.Habitacion;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.modelo.TipoHabitacion;
import py.hotelparaguay.util.JPAUtil;

/**
 * Carga las habitaciones del hotel la primera vez y, en modo demo, algunos datos de ejemplo.
 */
public final class DatosIniciales {

    private DatosIniciales() {}

    public static void cargar(ModoBaseDatos modo) {
        HabitacionDAO habitacionDAO = new HabitacionDAO();
        if (habitacionDAO.contar() == 0) {
            JPAUtil.ejecutarEnTransaccion(em -> {
                // Piso 1: Ejecutiva Standard · Piso 2: Ejecutiva Turista
                // Piso 3: Suite Standard     · Piso 4: Suite de Lujo
                TipoHabitacion[] porPiso = {
                        TipoHabitacion.EJECUTIVA_STANDARD, TipoHabitacion.EJECUTIVA_TURISTA,
                        TipoHabitacion.SUITE_STANDARD, TipoHabitacion.SUITE_LUJO};
                for (int piso = 1; piso <= 4; piso++) {
                    int cantidad = piso == 4 ? 4 : 6;
                    for (int i = 1; i <= cantidad; i++) {
                        em.persist(new Habitacion(piso * 100 + i, porPiso[piso - 1], piso));
                    }
                }
            });
        }

        if (modo == ModoBaseDatos.H2 && new ClienteDAO().contar() == 0) {
            cargarEjemplos();
        }
    }

    /** Datos ficticios para probar el sistema sin cargar nada a mano. */
    private static void cargarEjemplos() {
        ClienteController clientes = new ClienteController();
        ReservaController reservas = new ReservaController();
        HabitacionDAO habitaciones = new HabitacionDAO();

        Cliente a = clientes.guardar(new Cliente("Ana Benítez", "1234567", "0981 111 222", "ana@ejemplo.com"));
        Cliente b = clientes.guardar(new Cliente("Carlos Giménez", "2345678", "0971 333 444", ""));
        Cliente c = clientes.guardar(new Cliente("María Fernández", "3456789", "0991 555 666", "maria@ejemplo.com"));
        clientes.guardar(new Cliente("Jorge Villalba", "4567890", "0982 777 888", ""));

        LocalDate hoy = LocalDate.now();
        reservas.registrar(nueva(a, habitaciones.buscar(401).orElseThrow(), 2, hoy, hoy.plusDays(3), true, false, true));
        reservas.registrar(nueva(b, habitaciones.buscar(203).orElseThrow(), 1, hoy, hoy.plusDays(2), false, true, false));
        Reserva r = reservas.registrar(nueva(c, habitaciones.buscar(105).orElseThrow(), 2, hoy, hoy.plusDays(1), true, true, false));
        reservas.registrarSalida(r, hoy.plusDays(1));
    }

    private static Reserva nueva(Cliente c, Habitacion h, int ocupantes, LocalDate llegada, LocalDate salida,
                                 boolean almuerzo, boolean lavanderia, boolean bold) {
        Reserva r = new Reserva();
        r.setCliente(c);
        r.setHabitacion(h);
        r.setCantidadOcupantes(ocupantes);
        r.setFechaLlegada(llegada);
        r.setFechaSalidaPrevista(salida);
        r.setIncluyeAlmuerzo(almuerzo);
        r.setIncluyeLavanderia(lavanderia);
        r.setIncluyeBold(bold);
        return r;
    }
}
