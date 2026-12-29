package py.hotelparaguay.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Utilidades de formato para montos y fechas. */
public final class Formato {

    public static final Locale ES_PY = Locale.forLanguageTag("es-PY");
    public static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' uuuu", ES_PY);

    private Formato() {}

    public static String moneda(BigDecimal monto) {
        if (monto == null) {
            return "-";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(ES_PY);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "US$ " + nf.format(monto);
    }

    public static String fecha(LocalDate f) {
        return f == null ? "-" : FECHA.format(f);
    }

    public static String fechaLarga(LocalDate f) {
        String s = FECHA_LARGA.format(f);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Devuelve la fecha o {@code null} si el texto no es una fecha válida dd/MM/aaaa. */
    public static LocalDate parsearFecha(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
