package py.hotelparaguay.controlador;

import java.util.List;
import java.util.regex.Pattern;

import py.hotelparaguay.dao.ClienteDAO;
import py.hotelparaguay.dao.ReservaDAO;
import py.hotelparaguay.modelo.Cliente;

/**
 * Reglas de negocio de clientes (alta, modificación, baja, búsqueda).
 * Incluye la "Tarea" pendiente de la versión original: validar nombre, documento y teléfono.
 */
public class ClienteController {

    private static final Pattern DOCUMENTO = Pattern.compile("[0-9A-Za-z.\\-]{3,20}");
    private static final Pattern TELEFONO = Pattern.compile("[0-9+()\\-\\s]{6,30}");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$");

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    public List<Cliente> listar() {
        return clienteDAO.listarTodos();
    }

    public List<Cliente> buscar(String texto) {
        return texto == null || texto.isBlank() ? listar() : clienteDAO.buscarPorTexto(texto);
    }

    /** Alta o modificación según tenga id o no. */
    public Cliente guardar(Cliente c) {
        normalizar(c);
        validar(c);
        clienteDAO.buscarPorDocumento(c.getNroDocumento())
                .filter(otro -> !otro.getIdCliente().equals(c.getIdCliente()))
                .ifPresent(otro -> {
                    throw new ValidacionException("documento",
                            "Ya existe un cliente con el documento " + c.getNroDocumento()
                                    + " (" + otro.getNombreTitular() + ").");
                });
        return c.getIdCliente() == null ? clienteDAO.guardar(c) : clienteDAO.actualizar(c);
    }

    public void eliminar(Cliente c) {
        long reservas = reservaDAO.contarPorCliente(c.getIdCliente());
        if (reservas > 0) {
            throw new ValidacionException("No se puede eliminar a " + c.getNombreTitular()
                    + " porque tiene " + reservas + " reserva(s) registrada(s).");
        }
        clienteDAO.eliminar(c.getIdCliente());
    }

    public long contar() {
        return clienteDAO.contar();
    }

    private void normalizar(Cliente c) {
        c.setNombreTitular(limpiar(c.getNombreTitular()).replaceAll("\\s+", " "));
        c.setNroDocumento(limpiar(c.getNroDocumento()).toUpperCase());
        c.setTelefonoContacto(limpiar(c.getTelefonoContacto()));
        c.setEmail(limpiar(c.getEmail()).toLowerCase());
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }

    void validar(Cliente c) {
        if (c.getNombreTitular().length() < 3) {
            throw new ValidacionException("nombre", "El nombre del titular debe tener al menos 3 caracteres.");
        }
        if (c.getNombreTitular().length() > 100) {
            throw new ValidacionException("nombre", "El nombre no puede superar los 100 caracteres.");
        }
        if (!c.getNombreTitular().matches("[\\p{L} .'\\-]+")) {
            throw new ValidacionException("nombre", "El nombre solo puede contener letras y espacios.");
        }
        if (!DOCUMENTO.matcher(c.getNroDocumento()).matches()) {
            throw new ValidacionException("documento",
                    "Número de documento inválido (3 a 20 caracteres, sin espacios).");
        }
        if (c.getTelefonoContacto().isEmpty()) {
            throw new ValidacionException("telefono", "Debe ingresar un teléfono de contacto.");
        }
        if (!TELEFONO.matcher(c.getTelefonoContacto()).matches()) {
            throw new ValidacionException("telefono", "Teléfono inválido. Ejemplo: 0981 123 456");
        }
        if (!c.getEmail().isEmpty() && !EMAIL.matcher(c.getEmail()).matches()) {
            throw new ValidacionException("email", "El email no tiene un formato válido.");
        }
    }
}
