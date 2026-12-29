package py.hotelparaguay.modelo;

import java.math.BigDecimal;

/** Desglose del importe de una estadía. */
public record DetalleCobro(long noches,
                           BigDecimal habitacion,
                           BigDecimal almuerzo,
                           BigDecimal lavanderia,
                           BigDecimal bold) {

    public BigDecimal total() {
        return habitacion.add(almuerzo).add(lavanderia).add(bold);
    }
}
