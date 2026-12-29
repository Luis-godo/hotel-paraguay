package py.hotelparaguay.controlador;

/** Error de negocio o de validación con un mensaje apto para mostrar al usuario. */
public class ValidacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Nombre del campo con error (para resaltarlo en el formulario), puede ser null. */
    private final String campo;

    public ValidacionException(String mensaje) {
        this(null, mensaje);
    }

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
