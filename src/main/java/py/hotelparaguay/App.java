package py.hotelparaguay;

import java.awt.Color;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.config.Configuracion;
import py.hotelparaguay.config.ModoBaseDatos;
import py.hotelparaguay.controlador.DatosIniciales;
import py.hotelparaguay.util.JPAUtil;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.VentanaPrincipal;

/**
 * Punto de entrada del sistema Hotel Paraguay.
 * <ol>
 *   <li>Aplica el tema visual.</li>
 *   <li>Muestra una pantalla de carga mientras Hibernate se conecta a la base.</li>
 *   <li>Si MySQL no está disponible, ofrece continuar en modo demo (H2).</li>
 * </ol>
 */
public class App {

    /** Referencia fuerte para que la configuración de logging no se pierda. */
    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING);
        System.setProperty("flatlaf.uiScale.allowScaleDown", "true");
        SwingUtilities.invokeLater(() -> {
            Estilo.aplicarTema(Configuracion.get().isTemaOscuro());
            conectar(Configuracion.get().getModo());
        });
    }

    private static void conectar(ModoBaseDatos modo) {
        JWindow splash = crearSplash(modo);
        splash.setVisible(true);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                JPAUtil.iniciar(modo);
                DatosIniciales.cargar(modo);
                return null;
            }

            @Override
            protected void done() {
                splash.dispose();
                try {
                    get();
                    new VentanaPrincipal().setVisible(true);
                } catch (Exception e) {
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    causa.printStackTrace();
                    manejarErrorConexion(modo, causa);
                }
            }
        }.execute();
    }

    private static void manejarErrorConexion(ModoBaseDatos modo, Throwable error) {
        Throwable raiz = error;
        while (raiz.getCause() != null) raiz = raiz.getCause();

        String mensaje = "<html><body style='width:380px'>"
                + "<b>No se pudo conectar a " + modo.getDescripcion() + ".</b><br><br>"
                + (modo == ModoBaseDatos.MYSQL
                    ? "Verifique que el servidor MySQL esté iniciado y que el usuario y la clave en "
                      + "<code>hotel.properties</code> sean correctos.<br><br>"
                      + "También puede continuar en <b>modo demo</b>: usa una base de datos local (H2) "
                      + "que no requiere instalar nada.<br><br>"
                    : "")
                + "<font color='gray'>Detalle: " + escapar(String.valueOf(raiz.getMessage())) + "</font></body></html>";

        Object[] opciones = modo == ModoBaseDatos.MYSQL
                ? new Object[] {"Usar modo demo", "Reintentar", "Salir"}
                : new Object[] {"Reintentar", "Salir"};
        int r = JOptionPane.showOptionDialog(null, mensaje, "Hotel Paraguay · Conexión",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[0]);
        String elegido = r < 0 ? "Salir" : opciones[r].toString();
        switch (elegido) {
            case "Usar modo demo" -> conectar(ModoBaseDatos.H2);
            case "Reintentar" -> conectar(modo);
            default -> System.exit(1);
        }
    }

    private static JWindow crearSplash(ModoBaseDatos modo) {
        JWindow w = new JWindow();
        JPanel p = new JPanel(new MigLayout("insets 34 40 30 40, wrap, fillx", "[center, 320!]"));
        p.setBackground(Estilo.SIDEBAR_FONDO);
        p.setBorder(BorderFactory.createLineBorder(new Color(0x1E293B)));
        JLabel logo = new JLabel(Estilo.icono("hotel", 54, Estilo.ACENTO));
        JLabel titulo = new JLabel("Hotel Paraguay");
        titulo.setForeground(Color.WHITE);
        titulo.putClientProperty(FlatClientProperties.STYLE, "font:bold +12");
        JLabel sub = new JLabel("Conectando a " + modo.getDescripcion() + "…");
        sub.setForeground(Estilo.SIDEBAR_TEXTO);
        JProgressBar barra = new JProgressBar();
        barra.setIndeterminate(true);
        barra.putClientProperty(FlatClientProperties.STYLE, "arc:999");
        p.add(logo, "gapbottom 8");
        p.add(titulo);
        p.add(sub, "gapbottom 18");
        p.add(barra, "growx, h 6!");
        w.setContentPane(p);
        w.pack();
        w.setLocationRelativeTo(null);
        return w;
    }

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
