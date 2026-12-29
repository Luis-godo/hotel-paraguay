package py.hotelparaguay.vista.paneles;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ClienteController;
import py.hotelparaguay.modelo.Cliente;
import py.hotelparaguay.util.Formato;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.VentanaPrincipal;
import py.hotelparaguay.vista.componentes.Notificacion;
import py.hotelparaguay.vista.componentes.Pagina;
import py.hotelparaguay.vista.componentes.Tablas;
import py.hotelparaguay.vista.componentes.Tablas.Columna;

/**
 * Gestión de clientes: listado con búsqueda, alta, edición y baja.
 * (Unifica "AltaCliente" y "ListaClientes" de la versión original.)
 */
public class ClientesPanel extends Pagina {

    private static final long serialVersionUID = 1L;

    private final ClienteController controller = new ClienteController();
    private final JTextField txtBuscar = new JTextField(26);
    private final JLabel lblCantidad = Estilo.tenue("");

    private final List<Columna<Cliente>> columnas = List.of(
            new Columna<>("Código", Cliente::getIdCliente, 70),
            new Columna<>("Nombre del titular", Cliente::getNombreTitular, 240),
            new Columna<>("Documento", Cliente::getNroDocumento, 120),
            new Columna<>("Teléfono", Cliente::getTelefonoContacto, 130),
            new Columna<>("Email", c -> c.getEmail() == null || c.getEmail().isBlank() ? "—" : c.getEmail(), 200),
            new Columna<>("Registrado", c -> Formato.fecha(c.getFechaRegistro()), 100));
    private final Tablas.Modelo<Cliente> modelo = new Tablas.Modelo<>(columnas);
    private final JTable tabla = Tablas.crear(modelo, columnas);

    private final JButton btnEditar = Estilo.botonSecundario("Editar", "editar");
    private final JButton btnEliminar = Estilo.botonPeligro("Eliminar", "eliminar");

    public ClientesPanel(VentanaPrincipal ventana) {
        super("Clientes", "Titulares de las reservas del hotel");

        JButton btnNuevo = Estilo.botonPrimario("Nuevo cliente", "mas");
        btnNuevo.addActionListener(e -> abrirFormulario(null));
        acciones.add(btnNuevo);

        // Barra de herramientas
        Estilo.placeholder(txtBuscar, "Buscar por nombre, documento, teléfono o email…");
        txtBuscar.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Estilo.icono("buscar", 16,
                () -> javax.swing.UIManager.getColor("Label.disabledForeground")));
        txtBuscar.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "margin:6,8,6,8");
        Timer demora = new Timer(250, e -> refrescar());
        demora.setRepeats(false);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { demora.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { demora.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { demora.restart(); }
        });

        btnEditar.addActionListener(e -> abrirFormulario(seleccionado()));
        btnEliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && seleccionado() != null) abrirFormulario(seleccionado());
            }
        });

        JPanel card = Estilo.tarjeta(new MigLayout("insets 18 0 0 0, fill", "[grow]", "[]14[grow, fill]"));
        JPanel barra = new JPanel(new MigLayout("insets 0 18 0 18, fillx", "[]16[grow][][]"));
        barra.setOpaque(false);
        barra.add(txtBuscar, "w 380!");
        barra.add(lblCantidad);
        barra.add(btnEditar);
        barra.add(btnEliminar);
        card.add(barra, "growx, wrap");
        card.add(Tablas.scroll(tabla), "grow");
        contenido.add(card);
        actualizarBotones();
    }

    private Cliente seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : modelo.getFila(tabla.convertRowIndexToModel(fila));
    }

    private void actualizarBotones() {
        boolean haySel = seleccionado() != null;
        btnEditar.setEnabled(haySel);
        btnEliminar.setEnabled(haySel);
    }

    @Override
    public void refrescar() {
        ejecutar(() -> {
            List<Cliente> lista = controller.buscar(txtBuscar.getText());
            modelo.setFilas(lista);
            lblCantidad.setText(lista.size() + (lista.size() == 1 ? " cliente" : " clientes"));
            actualizarBotones();
        });
    }

    private void abrirFormulario(Cliente c) {
        ClienteDialogo dlg = new ClienteDialogo(javax.swing.SwingUtilities.getWindowAncestor(this), c, controller);
        dlg.setVisible(true);
        if (dlg.getResultado() != null) {
            Notificacion.exito(this, c == null ? "Cliente registrado correctamente." : "Cambios guardados.");
            refrescar();
        }
    }

    private void eliminar() {
        Cliente c = seleccionado();
        if (c == null) return;
        int r = JOptionPane.showConfirmDialog(this,
                "¿Eliminar al cliente \"" + c.getNombreTitular() + "\"?\nEsta acción no se puede deshacer.",
                "Eliminar cliente", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            ejecutar(() -> {
                controller.eliminar(c);
                Notificacion.exito(this, "Cliente eliminado.");
                refrescar();
            });
        }
    }
}
