package py.hotelparaguay.vista.paneles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTable;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ReservaController;
import py.hotelparaguay.controlador.ValidacionException;
import py.hotelparaguay.modelo.DetalleCobro;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.VentanaPrincipal;
import py.hotelparaguay.vista.componentes.CampoFecha;
import py.hotelparaguay.vista.componentes.Notificacion;
import py.hotelparaguay.vista.componentes.Pagina;
import py.hotelparaguay.vista.componentes.Tablas;
import py.hotelparaguay.vista.componentes.Tablas.Columna;

/**
 * Registro de salidas (check-out): calcula el importe final y libera la habitación.
 * (Implementa el "RegistroSalidas" que quedó pendiente en la versión original.)
 */
public class SalidaPanel extends Pagina {

    private static final long serialVersionUID = 1L;

    private final ReservaController reservas = new ReservaController();

    private final List<Columna<Reserva>> columnas = List.of(
            new Columna<>("Hab.", r -> r.getHabitacion().getNroHabitacion(), 60),
            new Columna<>("Titular", r -> r.getCliente().getNombreTitular(), 190),
            new Columna<>("Llegada", Reserva::getFechaLlegada, 95),
            new Columna<>("Salida prev.", Reserva::getFechaSalidaPrevista, 95),
            new Columna<>("Ocup.", Reserva::getCantidadOcupantes, 60));
    private final Tablas.Modelo<Reserva> modelo = new Tablas.Modelo<>(columnas);
    private final JTable tabla = Tablas.crear(modelo, columnas);

    private final JLabel dTitulo = Estilo.titulo("Seleccione una reserva", "h3");
    private final JLabel dCliente = new JLabel("—");
    private final JLabel dDocumento = new JLabel("—");
    private final JLabel dHabitacion = new JLabel("—");
    private final JLabel dLlegada = new JLabel("—");
    private final JLabel dServicios = new JLabel("—");
    private final CampoFecha txtSalida = new CampoFecha(LocalDate.now());
    private final JLabel dNoches = new JLabel("—");
    private final JLabel dAlojamiento = new JLabel("—");
    private final JLabel dExtras = new JLabel("—");
    private final JLabel dTotal = new JLabel(Formato.moneda(BigDecimal.ZERO));
    private final JButton btnSalida = Estilo.botonPrimario("Registrar salida y cobrar", "check");
    private final JButton btnCancelar = Estilo.botonPeligro("Cancelar reserva", "cancelar");

    public SalidaPanel(VentanaPrincipal ventana) {
        super("Registrar salida", "Check-out de huéspedes: cálculo del importe final");

        JPanel cuerpo = new JPanel(new MigLayout("insets 0, fill, gap 18", "[grow 58, fill][grow 42, fill]", "[grow, fill]"));
        cuerpo.setOpaque(false);

        JPanel cardTabla = Estilo.tarjeta(new MigLayout("insets 20 0 6 0, fill", "[grow]", "[]4[]12[grow, fill]"));
        cardTabla.add(Estilo.titulo("Reservas activas", "h3"), "gapleft 20, wrap");
        cardTabla.add(Estilo.tenue("Elija la habitación que se retira"), "gapleft 20, wrap");
        cardTabla.add(Tablas.scroll(tabla), "grow");
        cuerpo.add(cardTabla, "grow");
        cuerpo.add(crearDetalle(), "growx, aligny top");
        contenido.add(cuerpo);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalle();
        });
        txtSalida.alCambiar(f -> mostrarDetalle());
        btnSalida.addActionListener(e -> registrarSalida());
        btnCancelar.addActionListener(e -> cancelarReserva());
    }

    private JPanel crearDetalle() {
        JPanel d = Estilo.tarjeta(new MigLayout("insets 24 26 26 26, fillx, wrap 2", "[]20[grow, right]", ""));
        d.add(dTitulo, "span 2, left, gapbottom 14");
        d.add(Estilo.tenue("Titular"));
        d.add(dCliente);
        d.add(Estilo.tenue("Documento"));
        d.add(dDocumento);
        d.add(Estilo.tenue("Habitación"));
        d.add(dHabitacion);
        d.add(Estilo.tenue("Llegada"));
        d.add(dLlegada);
        d.add(Estilo.tenue("Servicios"));
        d.add(dServicios, "gapbottom 12");
        d.add(new JSeparator(), "span 2, growx, gapbottom 12");

        JLabel l = new JLabel("Fecha real de salida");
        l.putClientProperty(FlatClientProperties.STYLE, "font:bold -1");
        d.add(l, "span 2, left");
        d.add(txtSalida, "span 2, growx, gapbottom 12");

        d.add(Estilo.tenue("Noches"));
        d.add(dNoches);
        d.add(Estilo.tenue("Alojamiento"));
        d.add(dAlojamiento);
        d.add(Estilo.tenue("Servicios adicionales"));
        d.add(dExtras, "gapbottom 12");
        d.add(new JSeparator(), "span 2, growx, gapbottom 12");

        JLabel lt = new JLabel("Total a cobrar");
        lt.putClientProperty(FlatClientProperties.STYLE, "font:bold +2");
        dTotal.putClientProperty(FlatClientProperties.STYLE, "font:bold +10; foreground:$Component.accentColor");
        d.add(lt, "span 2, left");
        d.add(dTotal, "span 2, left, gapbottom 20");
        d.add(btnSalida, "span 2, growx, h 42!");
        d.add(btnCancelar, "span 2, growx, gaptop 6");
        return d;
    }

    private Reserva seleccionada() {
        int f = tabla.getSelectedRow();
        return f < 0 ? null : modelo.getFila(tabla.convertRowIndexToModel(f));
    }

    @Override
    public void refrescar() {
        ejecutar(() -> {
            modelo.setFilas(reservas.activas());
            txtSalida.setFecha(LocalDate.now());
            mostrarDetalle();
        });
    }

    public void seleccionarPorHabitacion(Integer nro) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (Objects.equals(modelo.getFila(i).getHabitacion().getNroHabitacion(), nro)) {
                int vista = tabla.convertRowIndexToView(i);
                tabla.setRowSelectionInterval(vista, vista);
                tabla.scrollRectToVisible(tabla.getCellRect(vista, 0, true));
                return;
            }
        }
    }

    private void mostrarDetalle() {
        Reserva r = seleccionada();
        btnSalida.setEnabled(r != null);
        btnCancelar.setEnabled(r != null);
        if (r == null) {
            dTitulo.setText(modelo.getRowCount() == 0 ? "No hay reservas activas" : "Seleccione una reserva");
            for (JLabel l : List.of(dCliente, dDocumento, dHabitacion, dLlegada, dServicios, dNoches, dAlojamiento, dExtras)) {
                l.setText("—");
            }
            dTotal.setText(Formato.moneda(BigDecimal.ZERO));
            return;
        }
        dTitulo.setText("Reserva #" + r.getIdReserva());
        dCliente.setText(r.getCliente().getNombreTitular());
        dDocumento.setText(r.getCliente().getNroDocumento());
        dHabitacion.setText(r.getHabitacion().getNroHabitacion() + " · " + r.getHabitacion().getTipo().getDescripcion());
        dLlegada.setText(Formato.fecha(r.getFechaLlegada()));
        dServicios.setText(r.getServiciosTexto());

        LocalDate salida = txtSalida.getFecha();
        boolean ok = salida != null && !salida.isBefore(r.getFechaLlegada());
        Estilo.marcarError(txtSalida, salida != null && !ok);
        btnSalida.setEnabled(ok);
        if (!ok) {
            dNoches.setText("—");
            dAlojamiento.setText("—");
            dExtras.setText("—");
            dTotal.setText(Formato.moneda(BigDecimal.ZERO));
            return;
        }
        DetalleCobro c = r.calcularCobro(salida);
        dNoches.setText(String.valueOf(c.noches()));
        dAlojamiento.setText(Formato.moneda(c.habitacion()));
        dExtras.setText(Formato.moneda(c.almuerzo().add(c.lavanderia()).add(c.bold())));
        dTotal.setText(Formato.moneda(c.total()));
    }

    private void registrarSalida() {
        Reserva r = seleccionada();
        if (r == null) return;
        try {
            DetalleCobro c = reservas.previsualizarSalida(r, txtSalida.getFecha());
            int ok = JOptionPane.showConfirmDialog(this,
                    "<html><b>Habitación " + r.getHabitacion().getNroHabitacion() + "</b> — " + r.getCliente().getNombreTitular()
                            + "<br><br>Noches: " + c.noches()
                            + "<br>Total a cobrar: <b>" + Formato.moneda(c.total()) + "</b><br><br>¿Confirmar la salida?</html>",
                    "Confirmar salida", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
            Reserva fin = reservas.registrarSalida(r, txtSalida.getFecha());
            Notificacion.exito(this, "Salida registrada. Habitación " + r.getHabitacion().getNroHabitacion()
                    + " liberada · Cobrado " + Formato.moneda(fin.getImporteTotal()));
            refrescar();
        } catch (ValidacionException ex) {
            Notificacion.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            mostrarErrorTecnico(this, ex);
        }
    }

    private void cancelarReserva() {
        Reserva r = seleccionada();
        if (r == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "¿Cancelar la reserva #" + r.getIdReserva() + " de " + r.getCliente().getNombreTitular()
                        + "?\nLa habitación quedará libre y no se cobrará importe.",
                "Cancelar reserva", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            ejecutar(() -> {
                reservas.cancelar(r);
                Notificacion.info(this, "Reserva #" + r.getIdReserva() + " cancelada.");
                refrescar();
            });
        }
    }
}
