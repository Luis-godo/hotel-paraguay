package py.hotelparaguay.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Reglas de cálculo del importe de una estadía.
 * <ul>
 *   <li>Se cobra por noche; una estadía de mismo día cuenta como 1 noche.</li>
 *   <li>Almuerzo: por persona y por noche.</li>
 *   <li>Lavandería y Bold: por noche (por habitación).</li>
 * </ul>
 */
public final class CalculadoraTarifa {

    public static final BigDecimal ALMUERZO_POR_PERSONA_NOCHE = BigDecimal.valueOf(25);
    public static final BigDecimal LAVANDERIA_POR_NOCHE = BigDecimal.valueOf(15);
    public static final BigDecimal BOLD_POR_NOCHE = BigDecimal.valueOf(30);

    private CalculadoraTarifa() {}

    public static long noches(LocalDate llegada, LocalDate salida) {
        if (llegada == null || salida == null) {
            return 0;
        }
        return Math.max(1, ChronoUnit.DAYS.between(llegada, salida));
    }

    public static DetalleCobro calcular(BigDecimal tarifaNoche, int ocupantes,
                                        boolean almuerzo, boolean lavanderia, boolean bold,
                                        LocalDate llegada, LocalDate salida) {
        BigDecimal n = BigDecimal.valueOf(noches(llegada, salida));
        BigDecimal hab = tarifaNoche.multiply(n);
        BigDecimal alm = almuerzo
                ? ALMUERZO_POR_PERSONA_NOCHE.multiply(BigDecimal.valueOf(ocupantes)).multiply(n)
                : BigDecimal.ZERO;
        BigDecimal lav = lavanderia ? LAVANDERIA_POR_NOCHE.multiply(n) : BigDecimal.ZERO;
        BigDecimal bol = bold ? BOLD_POR_NOCHE.multiply(n) : BigDecimal.ZERO;
        return new DetalleCobro(n.longValue(), hab, alm, lav, bol);
    }
}
