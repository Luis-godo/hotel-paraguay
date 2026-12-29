package py.hotelparaguay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import py.hotelparaguay.config.ModoBaseDatos;
import py.hotelparaguay.controlador.ClienteController;
import py.hotelparaguay.controlador.DatosIniciales;
import py.hotelparaguay.controlador.ReservaController;
import py.hotelparaguay.controlador.ValidacionException;
import py.hotelparaguay.dao.HabitacionDAO;
import py.hotelparaguay.modelo.CalculadoraTarifa;
import py.hotelparaguay.modelo.Cliente;
import py.hotelparaguay.modelo.DetalleCobro;
import py.hotelparaguay.modelo.EstadoReserva;
import py.hotelparaguay.modelo.Habitacion;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.JPAUtil;

/** Pruebas de reglas de negocio contra una base H2 en memoria. */
class HotelParaguayTest {

    private static final ClienteController clientes = new ClienteController();
    private static final ReservaController reservas = new ReservaController();

    @BeforeAll
    static void iniciar() {
        JPAUtil.iniciar(ModoBaseDatos.H2_MEMORIA);
        DatosIniciales.cargar(ModoBaseDatos.H2_MEMORIA);
    }

    @AfterAll
    static void cerrar() {
        JPAUtil.cerrar();
    }

    @Test
    void calculaTarifaConServicios() {
        LocalDate l = LocalDate.of(2026, 1, 10);
        // 3 noches en Suite de Lujo (800) con almuerzo para 2 (25 x 2) y bold (30)
        DetalleCobro d = CalculadoraTarifa.calcular(BigDecimal.valueOf(800), 2, true, false, true, l, l.plusDays(3));
        assertEquals(3, d.noches());
        assertEquals(0, BigDecimal.valueOf(2400).compareTo(d.habitacion()));
        assertEquals(0, BigDecimal.valueOf(150).compareTo(d.almuerzo()));
        assertEquals(0, BigDecimal.valueOf(90).compareTo(d.bold()));
        assertEquals(0, BigDecimal.valueOf(2640).compareTo(d.total()));
    }

    @Test
    void salidaElMismoDiaCobraUnaNoche() {
        LocalDate hoy = LocalDate.now();
        assertEquals(1, CalculadoraTarifa.noches(hoy, hoy));
    }

    @Test
    void cargaLas22Habitaciones() {
        assertEquals(22, new HabitacionDAO().contar());
    }

    @Test
    void validaDatosDelCliente() {
        assertThrows(ValidacionException.class, () -> clientes.guardar(new Cliente("A", "123456", "0981123456", "")));
        assertThrows(ValidacionException.class, () -> clientes.guardar(new Cliente("Pedro Gómez", "1", "0981123456", "")));
        assertThrows(ValidacionException.class, () -> clientes.guardar(new Cliente("Pedro Gómez", "998877", "", "")));
        assertThrows(ValidacionException.class, () -> clientes.guardar(new Cliente("Pedro Gómez", "998877", "0981123456", "malo@")));
    }

    @Test
    void noPermiteDocumentoDuplicado() {
        clientes.guardar(new Cliente("Luis Ramírez", "777001", "0981 000 001", ""));
        ValidacionException e = assertThrows(ValidacionException.class,
                () -> clientes.guardar(new Cliente("Otro Nombre", "777001", "0981 000 002", "")));
        assertEquals("documento", e.getCampo());
    }

    @Test
    void cicloCompletoDeReserva() {
        Cliente c = clientes.guardar(new Cliente("Sofía Duarte", "555123", "0985 123 123", "sofia@ejemplo.com"));
        Habitacion h = new HabitacionDAO().buscar(302).orElseThrow();
        LocalDate hoy = LocalDate.now();

        Reserva r = new Reserva();
        r.setCliente(c);
        r.setHabitacion(h);
        r.setCantidadOcupantes(2);
        r.setFechaLlegada(hoy);
        r.setFechaSalidaPrevista(hoy.plusDays(2));
        r.setIncluyeLavanderia(true);
        r = reservas.registrar(r);

        assertEquals(EstadoReserva.ACTIVA, r.getEstado());
        assertEquals(0, BigDecimal.valueOf(1030).compareTo(r.getImporteTotal())); // 2 x 500 + 2 x 15
        assertFalse(reservas.habitacionesDisponibles().contains(h));

        // No se puede volver a reservar la misma habitación ocupada
        Reserva otra = new Reserva();
        otra.setCliente(c);
        otra.setHabitacion(h);
        otra.setCantidadOcupantes(1);
        otra.setFechaLlegada(hoy);
        otra.setFechaSalidaPrevista(hoy.plusDays(1));
        assertThrows(ValidacionException.class, () -> reservas.registrar(otra));

        // Check-out a los 4 días: el importe se recalcula con la fecha real
        Reserva fin = reservas.registrarSalida(r, hoy.plusDays(4));
        assertEquals(EstadoReserva.FINALIZADA, fin.getEstado());
        assertEquals(0, BigDecimal.valueOf(2060).compareTo(fin.getImporteTotal()));
        assertTrue(reservas.habitacionesDisponibles().contains(h));

        // Listado por fecha
        List<Reserva> delDia = reservas.porFechaLlegada(hoy, hoy, EstadoReserva.FINALIZADA);
        assertTrue(delDia.stream().anyMatch(x -> x.getIdReserva().equals(fin.getIdReserva())));

        // Un cliente con reservas no se puede eliminar
        assertThrows(ValidacionException.class, () -> clientes.eliminar(c));
    }

    @Test
    void respetaCapacidadDeLaHabitacion() {
        Cliente c = clientes.guardar(new Cliente("Diego Ortiz", "556677", "0976 111 222", ""));
        Reserva r = new Reserva();
        r.setCliente(c);
        r.setHabitacion(new HabitacionDAO().buscar(101).orElseThrow()); // Ejecutiva Standard: máx 2
        r.setCantidadOcupantes(3);
        r.setFechaLlegada(LocalDate.now());
        r.setFechaSalidaPrevista(LocalDate.now().plusDays(1));
        ValidacionException e = assertThrows(ValidacionException.class, () -> reservas.registrar(r));
        assertEquals("ocupantes", e.getCampo());
    }
}
