package py.hotelparaguay.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.config.ModoBaseDatos;
import py.hotelparaguay.util.JPAUtil;
import py.hotelparaguay.vista.componentes.Pagina;
import py.hotelparaguay.vista.paneles.ClientesPanel;
import py.hotelparaguay.vista.paneles.InicioPanel;
import py.hotelparaguay.vista.paneles.ListadoReservasPanel;
import py.hotelparaguay.vista.paneles.NuevaReservaPanel;
import py.hotelparaguay.vista.paneles.SalidaPanel;

/**
 * Ventana principal: barra lateral de navegación + área de contenido.
 * Reemplaza el "MenuHotel" con JMenuBar de la versión original.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String INICIO = "inicio";
    public static final String CLIENTES = "clientes";
    public static final String RESERVA = "reserva";
    public static final String SALIDA = "salida";
    public static final String LISTADO = "listado";

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final Map<String, Pagina> paginas = new LinkedHashMap<>();
    private final Map<String, ItemMenu> items = new LinkedHashMap<>();

    private final InicioPanel inicio = new InicioPanel(this);
    private final ClientesPanel clientes = new ClientesPanel(this);
    private final NuevaReservaPanel reserva = new NuevaReservaPanel(this);
    private final SalidaPanel salida = new SalidaPanel(this);
    private final ListadoReservasPanel listado = new ListadoReservasPanel();

    public VentanaPrincipal() {
        super("Hotel Paraguay · Sistema de Reservas");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 760));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        setIconImages(java.util.List.of(
                Estilo.icono("hotel", 16, Estilo.ACENTO).getImage(),
                Estilo.icono("hotel", 32, Estilo.ACENTO).getImage(),
                Estilo.icono("hotel", 64, Estilo.ACENTO).getImage()));
        getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_BACKGROUND, Estilo.SIDEBAR_FONDO);
        getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_FOREGROUND, Estilo.SIDEBAR_TEXTO);

        registrar(INICIO, inicio);
        registrar(CLIENTES, clientes);
        registrar(RESERVA, reserva);
        registrar(SALIDA, salida);
        registrar(LISTADO, listado);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(crearBarraLateral(), BorderLayout.WEST);
        raiz.add(contenido, BorderLayout.CENTER);
        setContentPane(raiz);
        setJMenuBar(crearMenu());

        atajo("ctrl 1", INICIO);
        atajo("ctrl 2", CLIENTES);
        atajo("ctrl 3", RESERVA);
        atajo("ctrl 4", SALIDA);
        atajo("ctrl 5", LISTADO);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        navegar(INICIO);
    }

    private void registrar(String clave, Pagina p) {
        paginas.put(clave, p);
        contenido.add(p, clave);
    }

    private void atajo(String tecla, String destino) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), destino);
        getRootPane().getActionMap().put(destino, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { navegar(destino); }
        });
    }

    // ------------------------------------------------------------ navegación

    public void navegar(String clave) {
        items.forEach((k, item) -> item.setSeleccionado(k.equals(clave)));
        Pagina p = paginas.get(clave);
        try {
            p.refrescar();
        } catch (RuntimeException e) {
            e.printStackTrace();
            Pagina.mostrarErrorTecnico(p, e);
        }
        tarjetas.show(contenido, clave);
    }

    /** Abre "Nueva reserva" con la habitación ya elegida. */
    public void nuevaReserva(Integer nroHabitacion) {
        navegar(RESERVA);
        reserva.seleccionarHabitacion(nroHabitacion);
    }

    /** Abre "Registrar salida" con la reserva de esa habitación ya elegida. */
    public void registrarSalida(Integer nroHabitacion) {
        navegar(SALIDA);
        salida.seleccionarPorHabitacion(nroHabitacion);
    }

    private void salir() {
        int r = JOptionPane.showConfirmDialog(this, "¿Desea cerrar el sistema?", "Salir",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            JPAUtil.cerrar();
            dispose();
            System.exit(0);
        }
    }

    // ------------------------------------------------------- menú superior

    /** Menú clásico (Archivo / Opciones / Ayuda), además de la barra lateral. */
    private javax.swing.JMenuBar crearMenu() {
        javax.swing.JMenuBar mb = new javax.swing.JMenuBar();
        javax.swing.JMenu archivo = new javax.swing.JMenu("Archivo");
        archivo.add(menuItem("Clientes (alta / edición / baja)", "clientes", () -> navegar(CLIENTES)));
        archivo.addSeparator();
        archivo.add(menuItem("Registro de reservas", "reserva", () -> navegar(RESERVA)));
        archivo.add(menuItem("Registrar salidas", "salida", () -> navegar(SALIDA)));
        archivo.addSeparator();
        archivo.add(menuItem("Salir", null, this::salir));

        javax.swing.JMenu opciones = new javax.swing.JMenu("Opciones");
        opciones.add(menuItem("Inicio", "inicio", () -> navegar(INICIO)));
        opciones.add(menuItem("Listar clientes", "listado", () -> navegar(CLIENTES)));
        opciones.add(menuItem("Listar reservas por fecha", "calendario", () -> navegar(LISTADO)));

        javax.swing.JMenu ayuda = new javax.swing.JMenu("Ayuda");
        ayuda.add(menuItem("Acerca de", "info", () -> JOptionPane.showMessageDialog(this,
                "<html><b>Hotel Paraguay · Sistema de Reservas</b><br>Versión 2.0<br><br>"
                        + "Java Swing + JPA (Hibernate) · MySQL / H2<br><br>"
                        + "Atajos: Ctrl+1 … Ctrl+5 para cambiar de pantalla.</html>",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE)));

        mb.add(archivo);
        mb.add(opciones);
        mb.add(ayuda);
        return mb;
    }

    private javax.swing.JMenuItem menuItem(String texto, String icono, Runnable accion) {
        javax.swing.JMenuItem it = new javax.swing.JMenuItem(texto, icono == null ? null : Estilo.icono(icono, 16));
        it.addActionListener(e -> accion.run());
        return it;
    }

    // ------------------------------------------------------- barra lateral

    private JPanel crearBarraLateral() {
        JPanel barra = new JPanel(new MigLayout("insets 22 14 18 14, fillx, wrap, gap 0", "[fill, 220!]", ""));
        barra.setBackground(Estilo.SIDEBAR_FONDO);

        // Logo
        JPanel logo = new JPanel(new MigLayout("insets 0 6 0 0, gap 0", "[]12[]", "[]0[]"));
        logo.setOpaque(false);
        JLabel icono = new JLabel(Estilo.icono("hotel", 26, Color.WHITE)) {
            private static final long serialVersionUID = 1L;
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Estilo.ACENTO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icono.setPreferredSize(new Dimension(44, 44));
        icono.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel nombre = new JLabel("Hotel Paraguay");
        nombre.setForeground(Color.WHITE);
        nombre.putClientProperty(FlatClientProperties.STYLE, "font:bold +4");
        JLabel sub = new JLabel("Sistema de Reservas");
        sub.setForeground(Estilo.SIDEBAR_TENUE);
        sub.putClientProperty(FlatClientProperties.STYLE, "font:-1");
        logo.add(icono, "spany 2");
        logo.add(nombre, "wrap");
        logo.add(sub);
        barra.add(logo, "gapbottom 30");

        barra.add(seccion("PRINCIPAL"), "gapbottom 6");
        barra.add(item(INICIO, "Inicio", "inicio", "Ctrl+1"));
        barra.add(item(CLIENTES, "Clientes", "clientes", "Ctrl+2"));
        barra.add(seccion("OPERACIONES"), "gaptop 18, gapbottom 6");
        barra.add(item(RESERVA, "Nueva reserva", "reserva", "Ctrl+3"));
        barra.add(item(SALIDA, "Registrar salida", "salida", "Ctrl+4"));
        barra.add(seccion("CONSULTAS"), "gaptop 18, gapbottom 6");
        barra.add(item(LISTADO, "Reservas por fecha", "listado", "Ctrl+5"));

        barra.add(new JLabel(), "pushy, growy");

        // Indicador de base de datos
        ModoBaseDatos modo = JPAUtil.getModoActual();
        JLabel db = new JLabel("●  " + (modo == null ? "Sin conexión" : modo.getDescripcion()));
        db.setForeground(modo == ModoBaseDatos.MYSQL ? new Color(0x4ADE80) : new Color(0xFBBF24));
        db.putClientProperty(FlatClientProperties.STYLE, "font:-1");
        db.setToolTipText(modo == ModoBaseDatos.H2
                ? "Modo demo: los datos se guardan en la carpeta ./datos" : "Conectado a MySQL");
        barra.add(db, "gapleft 8, gapbottom 10");

        // Cambio de tema
        ItemMenu tema = new ItemMenu("Modo oscuro", Estilo.oscuro() ? "sol" : "luna", null);
        tema.setTexto(Estilo.oscuro() ? "Modo claro" : "Modo oscuro");
        tema.alHacerClic(() -> {
            Estilo.alternarTema();
            tema.setTexto(Estilo.oscuro() ? "Modo claro" : "Modo oscuro");
            tema.setIcono(Estilo.oscuro() ? "sol" : "luna");
            paginas.values().forEach(Pagina::refrescar);
        });
        barra.add(tema);
        return barra;
    }

    private JLabel seccion(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Estilo.SIDEBAR_TENUE);
        l.putClientProperty(FlatClientProperties.STYLE, "font:bold -2");
        l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0));
        return l;
    }

    private ItemMenu item(String clave, String texto, String icono, String atajo) {
        ItemMenu it = new ItemMenu(texto, icono, atajo);
        it.alHacerClic(() -> navegar(clave));
        items.put(clave, it);
        return it;
    }

    /** Opción de la barra lateral con estados normal / hover / seleccionado. */
    private static class ItemMenu extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JLabel lbl;
        private String icono;
        private boolean seleccionado;
        private boolean hover;
        private Runnable accion = () -> {};

        ItemMenu(String texto, String icono, String atajo) {
            super(new MigLayout("insets 10 12 10 12, gap 0", "[]12[grow][]", "[center]"));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            this.icono = icono;
            lbl = new JLabel(texto);
            lbl.setIcon(Estilo.icono(icono, 18, this::colorTexto));
            lbl.setIconTextGap(12);
            lbl.setForeground(Estilo.SIDEBAR_TEXTO);
            add(lbl, "cell 1 0");
            if (atajo != null) {
                setToolTipText(texto + "  (" + atajo + ")");
            }
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { accion.run(); }
            });
            getAccessibleContext().setAccessibleName(texto);
            setFocusable(true);
            getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "activar");
            getActionMap().put("activar", new AbstractAction() {
                private static final long serialVersionUID = 1L;
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { accion.run(); }
            });
        }

        private Color colorTexto() {
            return seleccionado || hover ? Color.WHITE : Estilo.SIDEBAR_TEXTO;
        }

        void alHacerClic(Runnable r) { this.accion = r; }

        void setTexto(String t) { lbl.setText(t); }

        void setIcono(String nombre) {
            this.icono = nombre;
            lbl.setIcon(Estilo.icono(icono, 18, this::colorTexto));
        }

        void setSeleccionado(boolean s) {
            seleccionado = s;
            lbl.setForeground(s ? Color.WHITE : Estilo.SIDEBAR_TEXTO);
            lbl.putClientProperty(FlatClientProperties.STYLE, s ? "font:bold" : null);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (seleccionado || hover) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(seleccionado ? Estilo.ACENTO : Estilo.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            lbl.setForeground(colorTexto());
            super.paintComponent(g);
        }
    }
}
