package py.hotelparaguay.vista.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Point;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import py.hotelparaguay.vista.Estilo;

/**
 * Notificación flotante ("toast") que aparece arriba a la derecha y se cierra sola.
 * Reemplaza los JOptionPane de "Cliente grabado!" que obligaban a hacer clic.
 */
public final class Notificacion {

    public enum Tipo {
        EXITO(Estilo.EXITO, "check"),
        ERROR(Estilo.PELIGRO, "alerta"),
        INFO(Estilo.ACENTO, "info");

        final Color color;
        final String icono;

        Tipo(Color color, String icono) {
            this.color = color;
            this.icono = icono;
        }
    }

    private static JWindow actual;
    private static Timer timer;

    private Notificacion() {}

    public static void exito(Component origen, String texto) { mostrar(origen, Tipo.EXITO, texto); }
    public static void error(Component origen, String texto) { mostrar(origen, Tipo.ERROR, texto); }
    public static void info(Component origen, String texto) { mostrar(origen, Tipo.INFO, texto); }

    public static void mostrar(Component origen, Tipo tipo, String texto) {
        Window owner = origen instanceof Window w ? w : SwingUtilities.getWindowAncestor(origen);
        if (owner == null || !owner.isShowing()) {
            return;
        }
        cerrar();

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        Color fondo = Estilo.oscuro() ? new Color(0x2B3341) : Color.WHITE;
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, tipo.color),
                BorderFactory.createEmptyBorder(14, 14, 14, 20)));

        JLabel icono = new JLabel(Estilo.icono(tipo.icono, 20, tipo.color));
        JLabel msg = new JLabel("<html><div style='width:260px'>" + escapar(texto) + "</div></html>");
        msg.setForeground(Estilo.oscuro() ? new Color(0xE2E8F0) : new Color(0x1E293B));
        panel.add(icono, BorderLayout.WEST);
        panel.add(msg, BorderLayout.CENTER);

        JWindow w = new JWindow(owner);
        w.setFocusableWindowState(false);
        w.setContentPane(panel);
        w.pack();
        try {
            w.setShape(new RoundRectangle2D.Double(0, 0, w.getWidth(), w.getHeight(), 14, 14));
        } catch (UnsupportedOperationException ignored) {
            // algunos sistemas no soportan ventanas con forma: se muestra rectangular
        }
        Point p = owner.getLocationOnScreen();
        w.setLocation(p.x + owner.getWidth() - w.getWidth() - 28, p.y + 64);
        w.setVisible(true);
        actual = w;

        timer = new Timer(3200, e -> cerrar());
        timer.setRepeats(false);
        timer.start();
    }

    private static void cerrar() {
        if (timer != null) {
            timer.stop();
        }
        if (actual != null) {
            actual.dispose();
            actual = null;
        }
    }

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
