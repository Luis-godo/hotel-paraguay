package py.hotelparaguay.vista.paneles;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ClienteController;
import py.hotelparaguay.controlador.ReservaController;
import py.hotelparaguay.modelo.Habitacion;
import py.hotelparaguay.modelo.Reserva;
import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.VentanaPrincipal;
import py.hotelparaguay.vista.componentes.Pagina;
import py.hotelparaguay.vista.componentes.Tablas;
import py.hotelparaguay.vista.componentes.Tablas.Columna;
import py.hotelparaguay.vista.componentes.TarjetaEstadistica;

/** Panel de inicio: indicadores, mapa de habitaciones y últimas reservas. */
public class InicioPanel extends Pagina {

    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final ReservaController reservas = new ReservaController();
    private final ClienteController clientes = new ClienteController();

    private final TarjetaEstadistica tLibres = new TarjetaEstadistica("Habitaciones libres", "cama", Estilo.EXITO, "");
    private final TarjetaEstadistica tOcupadas = new TarjetaEstadistica("Ocupación", "hotel", Estilo.ACENTO, "");
    private final TarjetaEstadistica tClientes = new TarjetaEstadistica("Clientes", "clientes", Estilo.VIOLETA, "registrados");
    private final TarjetaEstadistica tIngresos = new TarjetaEstadistica("Ingresos del mes", "dinero", Estilo.AVISO, "check-outs del mes");

    private final JPanel mapa = new JPanel(new MigLayout("insets 0, gap 10, wrap", "[grow, fill]"));
    private final List<Columna<Reserva>> columnas = List.of(
            new Columna<>("Cliente", r -> r.getCliente().getNombreTitular(), 170),
            new Columna<>("Hab.", r -> r.getHabitacion().getNroHabitacion(), 55),
            new Columna<>("Estado", Reserva::getEstado, 115));
    private final Tablas.Modelo<Reserva> modeloUltimas = new Tablas.Modelo<>(columnas);

    public InicioPanel(VentanaPrincipal ventana) {
        super("Inicio", Formato.fechaLarga(LocalDate.now()));
        this.ventana = ventana;

        acciones.add(Estilo.botonSecundario("Registrar salida", "salida"));
        ((javax.swing.JButton) acciones.getComponent(0)).addActionListener(e -> ventana.navegar(VentanaPrincipal.SALIDA));
        var btnNueva = Estilo.botonPrimario("Nueva reserva", "mas");
        btnNueva.addActionListener(e -> ventana.navegar(VentanaPrincipal.RESERVA));
        acciones.add(btnNueva);

        JPanel cuerpo = new JPanel(new MigLayout("insets 0, fill, gap 18", "[fill][grow, fill]", "[]18[grow, fill]"));
        cuerpo.setOpaque(false);

        JPanel stats = new JPanel(new MigLayout("insets 0, fillx, gap 18", "[fill, sg s, grow][fill, sg s, grow][fill, sg s, grow][fill, sg s, grow]"));
        stats.setOpaque(false);
        stats.add(tLibres);
        stats.add(tOcupadas);
        stats.add(tClientes);
        stats.add(tIngresos);
        cuerpo.add(stats, "span 2, wrap");

        // Mapa de habitaciones
        JPanel cardMapa = Estilo.tarjeta(new MigLayout("insets 20, fill", "[grow][]", "[]14[grow, fill]"));
        cardMapa.add(Estilo.titulo("Mapa de habitaciones", "h3"));
        JPanel leyenda = new JPanel(new MigLayout("insets 0, gap 14"));
        leyenda.setOpaque(false);
        leyenda.add(punto(Estilo.EXITO, "Libre"));
        leyenda.add(punto(Estilo.ACENTO, "Ocupada"));
        cardMapa.add(leyenda, "wrap");
        mapa.setOpaque(false);
        cardMapa.add(mapa, "span 2, grow");
        cuerpo.add(cardMapa, "grow");

        // Últimas reservas
        JPanel cardUlt = Estilo.tarjeta(new MigLayout("insets 20 0 8 0, fill", "[grow]", "[]10[grow, fill]"));
        cardUlt.add(Estilo.titulo("Últimas reservas", "h3"), "gapleft 20, wrap");
        JTable tabla = Tablas.crear(modeloUltimas, columnas);
        tabla.setRowSorter(null);
        cardUlt.add(Tablas.scroll(tabla), "grow");
        cuerpo.add(cardUlt, "grow");

        contenido.add(cuerpo);
    }

    private JLabel punto(Color c, String texto) {
        JLabel l = new JLabel(texto);
        l.setIcon(new javax.swing.Icon() {
            @Override public void paintIcon(java.awt.Component comp, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fillOval(x, y + 1, 10, 10);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 10; }
            @Override public int getIconHeight() { return 12; }
        });
        l.putClientProperty(FlatClientProperties.STYLE, "font:-1");
        return l;
    }

    @Override
    public void refrescar() {
        List<Habitacion> habitaciones = reservas.habitaciones();
        Map<Integer, Reserva> ocupadas = reservas.activas().stream()
                .collect(Collectors.toMap(r -> r.getHabitacion().getNroHabitacion(), Function.identity(), (a, b) -> a));

        int total = habitaciones.size();
        int ocup = ocupadas.size();
        tLibres.setValor(String.valueOf(total - ocup));
        tLibres.setDetalle("de " + total + " habitaciones");
        tOcupadas.setValor(total == 0 ? "0 %" : Math.round(ocup * 100.0 / total) + " %");
        tOcupadas.setDetalle(ocup + " reserva(s) activa(s)");
        tClientes.setValor(String.valueOf(clientes.contar()));
        tIngresos.setValor(Formato.moneda(reservas.ingresosDelMes()));

        // Mapa agrupado por piso (de arriba hacia abajo, como un edificio)
        mapa.removeAll();
        Map<Integer, List<Habitacion>> porPiso = new TreeMap<>(java.util.Comparator.reverseOrder());
        habitaciones.forEach(h -> porPiso.computeIfAbsent(h.getPiso(), k -> new java.util.ArrayList<>()).add(h));
        porPiso.forEach((piso, lista) -> {
            JPanel fila = new JPanel(new MigLayout("insets 0, gap 10", "[52!]" + "[fill, 84!]".repeat(6)));
            fila.setOpaque(false);
            JLabel lp = Estilo.tenue("Piso " + piso);
            lp.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground; font:bold -1");
            fila.add(lp);
            for (Habitacion h : lista) {
                fila.add(new TarjetaHabitacion(h, ocupadas.get(h.getNroHabitacion())));
            }
            mapa.add(fila);
        });
        mapa.revalidate();
        mapa.repaint();

        modeloUltimas.setFilas(reservas.ultimas(12));
    }

    /** Recuadro clickeable que representa una habitación en el mapa. */
    private class TarjetaHabitacion extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Habitacion h;
        private final Reserva r;
        private boolean hover;

        TarjetaHabitacion(Habitacion h, Reserva r) {
            this.h = h;
            this.r = r;
            setPreferredSize(new Dimension(84, 64));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(r == null
                    ? "<html><b>Habitación " + h.getNroHabitacion() + "</b> · libre<br>" + h.getTipo()
                      + " · " + Formato.moneda(h.getTipo().getTarifaNoche()) + "/noche<br><i>Clic para reservar</i></html>"
                    : "<html><b>Habitación " + h.getNroHabitacion() + "</b> · ocupada<br>" + r.getCliente().getNombreTitular()
                      + "<br>Salida prevista: " + Formato.fecha(r.getFechaSalidaPrevista())
                      + "<br><i>Clic para registrar la salida</i></html>");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    if (r == null) ventana.nuevaReserva(h.getNroHabitacion());
                    else ventana.registrarSalida(h.getNroHabitacion());
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            Color c = r == null ? Estilo.EXITO : Estilo.ACENTO;
            int w = getWidth(), ht = getHeight();
            g2.setColor(Estilo.suave(c));
            g2.fillRoundRect(0, 0, w, ht, 14, 14);
            if (hover) {
                g2.setColor(c);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 3, ht - 3, 14, 14);
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 10, 4, ht - 20, 4, 4);

            Font base = UIManager.getFont("Label.font");
            g2.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 4));
            g2.setColor(UIManager.getColor("Label.foreground"));
            g2.drawString(String.valueOf(h.getNroHabitacion()), 14, 28);

            g2.setFont(base.deriveFont(base.getSize2D() - 2));
            g2.setColor(UIManager.getColor("Label.disabledForeground"));
            String linea = r == null ? abreviar(h.getTipo().getDescripcion()) : primerNombre(r.getCliente().getNombreTitular());
            g2.drawString(linea, 14, 48);
            g2.dispose();
        }

        private String abreviar(String tipo) {
            return tipo.replace("Suite Ejecutiva", "Suite").replace("Ejecutiva", "Ejec.");
        }

        private String primerNombre(String n) {
            String s = n.split(" ")[0];
            return s.length() > 11 ? s.substring(0, 10) + "…" : s;
        }
    }
}
