package py.hotelparaguay.modelo;

import java.math.BigDecimal;

/**
 * Tipos de habitación del hotel con su tarifa por noche y capacidad máxima.
 * (Reemplaza el "short tipoHabitacion" con códigos 1..4 de la versión original.)
 */
public enum TipoHabitacion {

    SUITE_LUJO("Suite Ejecutiva de Lujo", 800, 4),
    SUITE_STANDARD("Suite Ejecutiva Standard", 500, 3),
    EJECUTIVA_TURISTA("Ejecutiva Turista", 350, 2),
    EJECUTIVA_STANDARD("Ejecutiva Standard", 250, 2);

    private final String descripcion;
    private final BigDecimal tarifaNoche;
    private final int capacidadMaxima;

    TipoHabitacion(String descripcion, int tarifaNoche, int capacidadMaxima) {
        this.descripcion = descripcion;
        this.tarifaNoche = BigDecimal.valueOf(tarifaNoche);
        this.capacidadMaxima = capacidadMaxima;
    }

    public String getDescripcion() { return descripcion; }
    public BigDecimal getTarifaNoche() { return tarifaNoche; }
    public int getCapacidadMaxima() { return capacidadMaxima; }

    @Override
    public String toString() {
        return descripcion;
    }
}
