package py.hotelparaguay.vista.componentes;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ValidacionException;
import py.hotelparaguay.vista.Estilo;

/**
 * Base de todas las pantallas: encabezado con título/subtítulo, zona de acciones
 * a la derecha y el contenido debajo.
 */
public abstract class Pagina extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final JPanel acciones = new JPanel(new MigLayout("insets 0, gap 8", "", "[center]"));
    protected final JPanel contenido = new JPanel(new BorderLayout());

    protected Pagina(String titulo, String subtitulo) {
        super(new BorderLayout(0, 18));
        putClientProperty(FlatClientProperties.STYLE, Estilo.FONDO_CONTENIDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JPanel cab = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]2[]"));
        cab.setOpaque(false);
        acciones.setOpaque(false);
        contenido.setOpaque(false);
        cab.add(Estilo.titulo(titulo, "h1"), "cell 0 0");
        cab.add(Estilo.tenue(subtitulo), "cell 0 1");
        cab.add(acciones, "cell 1 0 1 2, aligny center");

        add(cab, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
    }

    /** Se llama cada vez que la pantalla se muestra: recargar datos aquí. */
    public void refrescar() {}

    /**
     * Ejecuta una acción mostrando los errores de forma amigable.
     * Los {@link ValidacionException} se muestran como aviso; cualquier otro error, como error técnico.
     */
    protected void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (ValidacionException e) {
            Notificacion.error(this, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            mostrarErrorTecnico(this, e);
        }
    }

    public static void mostrarErrorTecnico(JComponent origen, Throwable e) {
        Throwable raiz = e;
        while (raiz.getCause() != null && raiz.getCause() != raiz) {
            raiz = raiz.getCause();
        }
        JOptionPane.showMessageDialog(origen,
                "Ocurrió un error inesperado al acceder a la base de datos.\n\n" + raiz.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
