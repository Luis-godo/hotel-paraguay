package py.hotelparaguay.vista.paneles;

import java.awt.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ClienteController;
import py.hotelparaguay.controlador.ReservaController;
import py.hotelparaguay.controlador.ValidacionException;
import py.hotelparaguay.modelo.CalculadoraTarifa;
import py.hotelparaguay.modelo.Cliente;
import py.hotelparaguay.modelo.DetalleCobro;
import py.hotelparaguay.modelo.Habitacion;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.VentanaPrincipal;
import py.hotelparaguay.vista.componentes.CampoFecha;
import py.hotelparaguay.vista.componentes.Notificacion;
import py.hotelparaguay.vista.componentes.Pagina;

/**
 * Registro de reservas con cálculo del importe estimado en tiempo real.
 * (Implementa el "RegistroReservas" que quedó pendiente en la versión original.)
 */
public class NuevaReservaPanel extends Pagina {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final ReservaController reservas = new ReservaController();
    private final ClienteController clientes = new ClienteController();

    private final JComboBox<Cliente> cboCliente = new JComboBox<>();
    private final JComboBox<Habitacion> cboHabitacion = new JComboBox<>();
    private final CampoFecha txtLlegada = new CampoFecha(LocalDate.now());
    private final CampoFecha txtSalida = new CampoFecha(LocalDate.now().plusDays(1));
    private final SpinnerNumberModel modeloOcupantes = new SpinnerNumberModel(1, 1, 4, 1);
    private final JSpinner spnOcupantes = new JSpinner(modeloOcupantes);
    private final JCheckBox chkAlmuerzo = new JCheckBox();
    private final JCheckBox chkLavanderia = new JCheckBox();
    private final JCheckBox chkBold = new JCheckBox();
    private final JLabel lblCapacidad = Estilo.tenue(" ");

    // Resumen
    private final JLabel rHabitacion = new JLabel("—");
    private final JLabel rNoches = new JLabel("—");
    private final JLabel rTarifa = valorDerecha();
    private final JLabel rAlmuerzo = valorDerecha();
    private final JLabel rLavanderia = valorDerecha();
    private final JLabel rBold = valorDerecha();
    private final JLabel rTotal = new JLabel("US$ 0,00");

    private final Map<String, JComponent> campos;

    public NuevaReservaPanel(VentanaPrincipal ventana) {
        super("Nueva reserva", "Registre el ingreso de un huésped a una habitación libre");
        this.ventana = ventana;
        campos = Map.of("cliente", cboCliente, "habitacion", cboHabitacion,
                "llegada", txtLlegada, "salida", txtSalida, "ocupantes", spnOcupantes);

        JPanel cuerpo = new JPanel(new MigLayout("insets 0, fill, gap 18", "[grow 60, fill][grow 40, fill]", "[top]"));
        cuerpo.setOpaque(false);
        cuerpo.add(crearFormulario(), "growx, aligny top");
        cuerpo.add(crearResumen(), "growx, aligny top");
        contenido.add(cuerpo);

        cboHabitacion.addActionListener(e -> { actualizarCapacidad(); recalcular(); });
        txtLlegada.alCambiar(f -> recalcular());
        txtSalida.alCambiar(f -> recalcular());
        spnOcupantes.addChangeListener(e -> recalcular());
        chkAlmuerzo.addActionListener(e -> recalcular());
        chkLavanderia.addActionListener(e -> recalcular());
        chkBold.addActionListener(e -> recalcular());
    }

    private JPanel crearFormulario() {
        JPanel f = Estilo.tarjeta(new MigLayout("insets 24 26 26 26, fillx, wrap 2", "[grow, fill]18[grow, fill]", ""));

        f.add(Estilo.titulo("Datos de la reserva", "h3"), "span 2, gapbottom 14");

        f.add(etiqueta("Cliente titular"), "span 2");
        JButton btnNuevoCliente = new JButton(Estilo.icono("mas", 16));
        btnNuevoCliente.setToolTipText("Registrar un cliente nuevo");
        btnNuevoCliente.addActionListener(e -> nuevoCliente());
        f.add(cboCliente, "span 2, split 2, growx");
        f.add(btnNuevoCliente, "w 36!, gapbottom 10");

        f.add(etiqueta("Habitación (solo se listan las libres)"), "span 2");
        f.add(cboHabitacion, "span 2, gapbottom 2");
        f.add(lblCapacidad, "span 2, gapbottom 10");

        f.add(etiqueta("Fecha de llegada"));
        f.add(etiqueta("Salida prevista"));
        f.add(txtLlegada, "gapbottom 10");
        f.add(txtSalida, "gapbottom 10");

        f.add(etiqueta("Cantidad de ocupantes"), "span 2");
        f.add(spnOcupantes, "w 120!, span 2, gapbottom 16");

        f.add(new JSeparator(), "span 2, gapbottom 12");
        f.add(etiqueta("Servicios adicionales"), "span 2, gapbottom 6");
        f.add(servicio(chkAlmuerzo, "Almuerzo",
                Formato.moneda(CalculadoraTarifa.ALMUERZO_POR_PERSONA_NOCHE) + " por persona / noche"), "span 2");
        f.add(servicio(chkLavanderia, "Lavandería",
                Formato.moneda(CalculadoraTarifa.LAVANDERIA_POR_NOCHE) + " por noche"), "span 2");
        f.add(servicio(chkBold, "Bold",
                Formato.moneda(CalculadoraTarifa.BOLD_POR_NOCHE) + " por noche"), "span 2");

        cboCliente.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v == null) setText("Seleccione un cliente…");
                return this;
            }
        });
        cboHabitacion.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Habitacion h) {
                    setText("<html><b>" + h.getNroHabitacion() + "</b> &nbsp;·&nbsp; " + h.getTipo().getDescripcion()
                            + " &nbsp;<font color='gray'>" + Formato.moneda(h.getTipo().getTarifaNoche()) + " / noche</font></html>");
                } else {
                    setText("No hay habitaciones libres");
                }
                return this;
            }
        });
        return f;
    }

    private JPanel servicio(JCheckBox chk, String titulo, String detalle) {
        JPanel p = new JPanel(new MigLayout("insets 10 12 10 12, fillx", "[]10[grow]", "[]0[]"));
        p.putClientProperty(FlatClientProperties.STYLE,
                "arc:12; [light]background:#F6F8FB; [dark]background:#1D232D");
        chk.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.putClientProperty(FlatClientProperties.STYLE, "font:bold");
        JLabel d = Estilo.tenue(detalle);
        d.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground; font:-1");
        p.add(chk, "spany 2");
        p.add(t, "wrap");
        p.add(d);
        p.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { chk.doClick(); }
        });
        return p;
    }

    private JPanel crearResumen() {
        JPanel r = Estilo.tarjeta(new MigLayout("insets 24 26 26 26, fillx, wrap 2", "[grow][right]", "[]"));
        r.add(Estilo.titulo("Resumen", "h3"), "span 2, gapbottom 4");
        r.add(Estilo.tenue("Importe estimado según la salida prevista"), "span 2, gapbottom 16");

        r.add(Estilo.tenue("Habitación"));
        r.add(rHabitacion);
        r.add(Estilo.tenue("Noches"));
        r.add(rNoches, "gapbottom 10");
        r.add(new JSeparator(), "span 2, growx, gapbottom 10");
        r.add(new JLabel("Alojamiento"));
        r.add(rTarifa);
        r.add(new JLabel("Almuerzo"));
        r.add(rAlmuerzo);
        r.add(new JLabel("Lavandería"));
        r.add(rLavanderia);
        r.add(new JLabel("Bold"));
        r.add(rBold, "gapbottom 10");
        r.add(new JSeparator(), "span 2, growx, gapbottom 12");

        JLabel lt = new JLabel("Total estimado");
        lt.putClientProperty(FlatClientProperties.STYLE, "font:bold +2");
        rTotal.putClientProperty(FlatClientProperties.STYLE, "font:bold +10; foreground:$Component.accentColor");
        r.add(lt, "span 2, wrap");
        r.add(rTotal, "span 2, left, gapbottom 20");

        JButton btnConfirmar = Estilo.botonPrimario("Confirmar reserva", "check");
        btnConfirmar.addActionListener(e -> confirmar());
        JButton btnLimpiar = Estilo.botonSecundario("Limpiar", "refrescar");
        btnLimpiar.addActionListener(e -> limpiar());
        r.add(btnConfirmar, "span 2, growx, h 42!");
        r.add(btnLimpiar, "span 2, growx, gaptop 6");
        return r;
    }

    private static JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.putClientProperty(FlatClientProperties.STYLE, "font:bold -1");
        return l;
    }

    private static JLabel valorDerecha() {
        return new JLabel(Formato.moneda(BigDecimal.ZERO));
    }

    // ----------------------------------------------------------- lógica

    @Override
    public void refrescar() {
        Cliente cliSel = (Cliente) cboCliente.getSelectedItem();
        Habitacion habSel = (Habitacion) cboHabitacion.getSelectedItem();

        List<Cliente> lista = clientes.listar();
        DefaultComboBoxModel<Cliente> mc = new DefaultComboBoxModel<>();
        lista.forEach(mc::addElement);
        cboCliente.setModel(mc);
        cboCliente.setSelectedItem(cliSel != null && lista.contains(cliSel) ? cliSel : null);

        List<Habitacion> libres = reservas.habitacionesDisponibles();
        DefaultComboBoxModel<Habitacion> mh = new DefaultComboBoxModel<>();
        libres.forEach(mh::addElement);
        cboHabitacion.setModel(mh);
        if (habSel != null && libres.contains(habSel)) {
            cboHabitacion.setSelectedItem(habSel);
        }
        actualizarCapacidad();
        recalcular();
    }

    /** Preselecciona una habitación (usado desde el mapa del panel de inicio). */
    public void seleccionarHabitacion(Integer nro) {
        for (int i = 0; i < cboHabitacion.getItemCount(); i++) {
            if (Objects.equals(cboHabitacion.getItemAt(i).getNroHabitacion(), nro)) {
                cboHabitacion.setSelectedIndex(i);
                return;
            }
        }
    }

    private void actualizarCapacidad() {
        Habitacion h = (Habitacion) cboHabitacion.getSelectedItem();
        int max = h == null ? 4 : h.getTipo().getCapacidadMaxima();
        modeloOcupantes.setMaximum(max);
        if ((Integer) modeloOcupantes.getValue() > max) {
            modeloOcupantes.setValue(max);
        }
        lblCapacidad.setText(h == null ? " " : "Capacidad máxima: " + max + " personas");
    }

    private void recalcular() {
        Habitacion h = (Habitacion) cboHabitacion.getSelectedItem();
        LocalDate llegada = txtLlegada.getFecha();
        LocalDate salida = txtSalida.getFecha();
        boolean fechasOk = llegada != null && salida != null && salida.isAfter(llegada);
        Estilo.marcarError(txtSalida, llegada != null && salida != null && !salida.isAfter(llegada));

        rHabitacion.setText(h == null ? "—" : h.getNroHabitacion() + " · " + h.getTipo().getDescripcion());
        if (h == null || !fechasOk) {
            rNoches.setText("—");
            for (JLabel l : List.of(rTarifa, rAlmuerzo, rLavanderia, rBold)) l.setText(Formato.moneda(BigDecimal.ZERO));
            rTotal.setText(Formato.moneda(BigDecimal.ZERO));
            return;
        }
        DetalleCobro d = CalculadoraTarifa.calcular(h.getTipo().getTarifaNoche(), (Integer) spnOcupantes.getValue(),
                chkAlmuerzo.isSelected(), chkLavanderia.isSelected(), chkBold.isSelected(), llegada, salida);
        rNoches.setText(String.valueOf(d.noches()));
        rTarifa.setText(Formato.moneda(d.habitacion()));
        rAlmuerzo.setText(Formato.moneda(d.almuerzo()));
        rLavanderia.setText(Formato.moneda(d.lavanderia()));
        rBold.setText(Formato.moneda(d.bold()));
        rTotal.setText(Formato.moneda(d.total()));
    }

    private void confirmar() {
        campos.values().forEach(c -> Estilo.marcarError(c, false));
        Reserva r = new Reserva();
        r.setCliente((Cliente) cboCliente.getSelectedItem());
        r.setHabitacion((Habitacion) cboHabitacion.getSelectedItem());
        r.setFechaLlegada(txtLlegada.getFecha());
        r.setFechaSalidaPrevista(txtSalida.getFecha());
        r.setCantidadOcupantes((Integer) spnOcupantes.getValue());
        r.setIncluyeAlmuerzo(chkAlmuerzo.isSelected());
        r.setIncluyeLavanderia(chkLavanderia.isSelected());
        r.setIncluyeBold(chkBold.isSelected());
        try {
            Reserva guardada = reservas.registrar(r);
            Notificacion.exito(this, "Reserva #" + guardada.getIdReserva() + " registrada · Habitación "
                    + guardada.getHabitacion().getNroHabitacion());
            limpiar();
            ventana.navegar(VentanaPrincipal.INICIO);
        } catch (ValidacionException ex) {
            JComponent c = campos.get(ex.getCampo());
            if (c != null) {
                Estilo.marcarError(c, true);
                c.requestFocusInWindow();
            }
            Notificacion.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            mostrarErrorTecnico(this, ex);
        }
    }

    private void limpiar() {
        cboCliente.setSelectedItem(null);
        txtLlegada.setFecha(LocalDate.now());
        txtSalida.setFecha(LocalDate.now().plusDays(1));
        spnOcupantes.setValue(1);
        chkAlmuerzo.setSelected(false);
        chkLavanderia.setSelected(false);
        chkBold.setSelected(false);
        campos.values().forEach(c -> Estilo.marcarError(c, false));
        refrescar();
    }

    private void nuevoCliente() {
        ClienteDialogo dlg = new ClienteDialogo(SwingUtilities.getWindowAncestor(this), null, clientes);
        dlg.setVisible(true);
        Cliente nuevo = dlg.getResultado();
        if (nuevo != null) {
            refrescar();
            cboCliente.setSelectedItem(nuevo);
            Notificacion.exito(this, "Cliente " + nuevo.getNombreTitular() + " registrado.");
        }
    }
}
