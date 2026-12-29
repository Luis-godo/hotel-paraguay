package py.hotelparaguay.modelo;

/** Ciclo de vida de una reserva. */
public enum EstadoReserva {
    ACTIVA("Activa"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada");

    private final String descripcion;

    EstadoReserva(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
