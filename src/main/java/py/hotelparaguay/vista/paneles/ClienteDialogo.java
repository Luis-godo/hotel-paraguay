package py.hotelparaguay.vista.paneles;

import java.awt.Window;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import com.formdev.flatlaf.FlatClientProperties;

import net.miginfocom.swing.MigLayout;
import py.hotelparaguay.controlador.ClienteController;
import py.hotelparaguay.controlador.ValidacionException;
import py.hotelparaguay.modelo.Cliente;
import py.hotelparaguay.vista.Estilo;
import py.hotelparaguay.vista.componentes.Pagina;

/** Formulario modal de alta / edición de cliente, con validación en línea. */
public class ClienteDialogo extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ClienteController controller;
    private final Cliente cliente;
    private Cliente resultado;

    private final JTextField txtNombre = new JTextField(28);
    private final JTextField txtDocumento = new JTextField(14);
    private final JTextField txtTelefono = new JTextField(14);
    private final JTextField txtEmail = new JTextField(28);
    private final JLabel lblError = new JLabel(" ");
    private final Map<String, JComponent> campos;

    public ClienteDialogo(Window owner, Cliente existente, ClienteController controller) {
        super(owner, existente == null ? "Nuevo cliente" : "Editar cliente", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        // Se trabaja sobre una copia para no alterar la fila de la tabla si se cancela
        this.cliente = new Cliente();
        if (existente != null) {
            cliente.setIdCliente(existente.getIdCliente());
            cliente.setFechaRegistro(existente.getFechaRegistro());
        }
        this.campos = Map.of("nombre", txtNombre, "documento", txtDocumento, "telefono", txtTelefono, "email", txtEmail);

        JPanel p = new JPanel(new MigLayout("insets 26 28 22 28, fillx, wrap 2", "[grow, fill]16[grow, fill]", ""));

        p.add(Estilo.titulo(existente == null ? "Nuevo cliente" : "Editar cliente", "h2"), "span 2");
        p.add(Estilo.tenue(existente == null ? "Complete los datos del titular de la reserva."
                : "Código de cliente: " + existente.getIdCliente()), "span 2, gapbottom 14");

        p.add(etiqueta("Nombre y apellido *"), "span 2");
        p.add(txtNombre, "span 2, gapbottom 8");
        p.add(etiqueta("Nro. de documento *"));
        p.add(etiqueta("Teléfono *"));
        p.add(txtDocumento, "gapbottom 8");
        p.add(txtTelefono, "gapbottom 8");
        p.add(etiqueta("Email (opcional)"), "span 2");
        p.add(txtEmail, "span 2");

        Estilo.placeholder(txtNombre, "Ej.: Ana Benítez");
        Estilo.placeholder(txtDocumento, "Ej.: 1234567");
        Estilo.placeholder(txtTelefono, "Ej.: 0981 123 456");
        Estilo.placeholder(txtEmail, "nombre@correo.com");
        campos.values().forEach(c -> c.putClientProperty(FlatClientProperties.STYLE, "margin:6,8,6,8"));

        lblError.setForeground(Estilo.PELIGRO);
        lblError.setIcon(null);
        p.add(lblError, "span 2, gaptop 10");

        JButton btnCancelar = Estilo.botonSecundario("Cancelar", null);
        JButton btnGuardar = Estilo.botonPrimario("Guardar", "check");
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());
        JPanel botones = new JPanel(new MigLayout("insets 0, gap 10", "push[][]"));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        p.add(botones, "span 2, gaptop 8");

        if (existente != null) {
            txtNombre.setText(existente.getNombreTitular());
            txtDocumento.setText(existente.getNroDocumento());
            txtTelefono.setText(existente.getTelefonoContacto());
            txtEmail.setText(existente.getEmail());
        }

        setContentPane(p);
        getRootPane().setDefaultButton(btnGuardar);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.putClientProperty(FlatClientProperties.STYLE, "font:bold -1");
        return l;
    }

    private void guardar() {
        campos.values().forEach(c -> Estilo.marcarError(c, false));
        lblError.setText(" ");
        cliente.setNombreTitular(txtNombre.getText());
        cliente.setNroDocumento(txtDocumento.getText());
        cliente.setTelefonoContacto(txtTelefono.getText());
        cliente.setEmail(txtEmail.getText());
        try {
            resultado = controller.guardar(cliente);
            dispose();
        } catch (ValidacionException ex) {
            lblError.setText(ex.getMessage());
            lblError.setIcon(Estilo.icono("alerta", 16, Estilo.PELIGRO));
            JComponent campo = campos.get(ex.getCampo());
            if (campo != null) {
                Estilo.marcarError(campo, true);
                campo.requestFocusInWindow();
            }
            pack();
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            Pagina.mostrarErrorTecnico(getRootPane(), ex);
        }
    }

    /** Cliente guardado, o {@code null} si se canceló. */
    public Cliente getResultado() {
        return resultado;
    }
}
