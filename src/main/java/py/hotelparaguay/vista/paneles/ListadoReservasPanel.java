package py.hotelparaguay.vista.paneles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ReservaController;
import py.hotelparaguay.modelo.EstadoReserva;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.componentes.CampoFecha;
import py.hotelparaguay.vista.componentes.Pagina;
import py.hotelparaguay.vista.componentes.Tablas;
import py.hotelparaguay.vista.componentes.Tablas.Columna;

/**
 * Consulta de reservas por rango de fecha de llegada.
 * (Implementa el "ListaReservas por Fecha" que quedó pendiente en la versión original.)
 */
public class ListadoReservasPanel extends Pagina {

    private static final long serialVersionUID = 1L;

    private final ReservaController reservas = new ReservaController();

    private final CampoFecha txtDesde = new CampoFecha(LocalDate.now().withDayOfMonth(1));
    private final CampoFecha txtHasta = new CampoFecha(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()));
    private final JComboBox<Object> cboEstado = new JComboBox<>();
    private final JLabel lblResumen = Estilo.tenue(" ");

    private final List<Columna<Reserva>> columnas = List.of(
            new Columna<>("#", Reserva::getIdReserva, 55),
            new Columna<>("Titular", r -> r.getCliente().getNombreTitular(), 180),
            new Columna<>("Hab.", r -> r.getHabitacion().getNroHabitacion(), 60),
            new Columna<>("Tipo", r -> r.getHabitacion().getTipo().getDescripcion(), 170),
            new Columna<>("Llegada", Reserva::getFechaLlegada, 95),
            new Columna<>("Salida", r -> r.getFechaSalida() != null ? r.getFechaSalida() : r.getFechaSalidaPrevista(), 95),
            new Columna<>("Ocup.", Reserva::getCantidadOcupantes, 60),
            new Columna<>("Servicios", Reserva::getServiciosTexto, 170),
            new Columna<>("Estado", Reserva::getEstado, 115),
            new Columna<>("Importe", Reserva::getImporteTotal, 120));
    private final Tablas.Modelo<Reserva> modelo = new Tablas.Modelo<>(columnas);
    private final JTable tabla = Tablas.crear(modelo, columnas);

    public ListadoReservasPanel() {
        super("Reservas por fecha", "Consulta por rango de fecha de llegada");

        cboEstado.addItem("Todos los estados");
        for (EstadoReserva e : EstadoReserva.values()) cboEstado.addItem(e);

        JButton btnBuscar = Estilo.botonPrimario("Buscar", "buscar");
        btnBuscar.addActionListener(e -> buscar());
        JButton btnMes = Estilo.botonSecundario("Este mes", null);
        btnMes.addActionListener(e -> {
            LocalDate h = LocalDate.now();
            txtDesde.setFecha(h.withDayOfMonth(1));
            txtHasta.setFecha(h.withDayOfMonth(h.lengthOfMonth()));
            buscar();
        });
        JButton btnHoy = Estilo.botonSecundario("Hoy", null);
        btnHoy.addActionListener(e -> {
            txtDesde.setFecha(LocalDate.now());
            txtHasta.setFecha(LocalDate.now());
            buscar();
        });

        JPanel card = Estilo.tarjeta(new MigLayout("insets 18 0 0 0, fill", "[grow]", "[]14[grow, fill]"));
        JPanel filtros = new JPanel(new MigLayout("insets 0 18 0 18, fillx", "[][150!]16[][150!]16[][170!]16[][][]push[]"));
        filtros.setOpaque(false);
        filtros.add(etiqueta("Desde"));
        filtros.add(txtDesde, "growx");
        filtros.add(etiqueta("Hasta"));
        filtros.add(txtHasta, "growx");
        filtros.add(etiqueta("Estado"));
        filtros.add(cboEstado, "growx");
        filtros.add(btnBuscar);
        filtros.add(btnHoy);
        filtros.add(btnMes);
        filtros.add(lblResumen);
        card.add(filtros, "growx, wrap");
        card.add(Tablas.scroll(tabla), "grow");
        contenido.add(card);
    }

    private static JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.putClientProperty(FlatClientProperties.STYLE, "font:bold -1");
        return l;
    }

    @Override
    public void refrescar() {
        buscar();
    }

    private void buscar() {
        ejecutar(() -> {
            EstadoReserva estado = cboEstado.getSelectedItem() instanceof EstadoReserva e ? e : null;
            List<Reserva> lista = reservas.porFechaLlegada(txtDesde.getFecha(), txtHasta.getFecha(), estado);
            modelo.setFilas(lista);
            BigDecimal total = lista.stream()
                    .filter(r -> r.getEstado() != EstadoReserva.CANCELADA)
                    .map(Reserva::getImporteTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            lblResumen.setText(lista.size() + " reserva(s)  ·  Total " + Formato.moneda(total));
        });
    }
}
