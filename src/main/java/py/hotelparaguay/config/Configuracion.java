package py.hotelparaguay.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lee la configuración de la aplicación desde {@code hotel.properties}.
 * <p>
 * Orden de búsqueda: primero el archivo en la carpeta de trabajo (editable por el usuario);
 * si no existe, se copia el archivo por defecto incluido en el programa.
 */
public final class Configuracion {

    public static final String ARCHIVO = "hotel.properties";

    private static Configuracion instancia;
    private final Properties props = new Properties();

    private Configuracion() {
        cargarPorDefecto();
        Path externo = Path.of(ARCHIVO);
        if (Files.exists(externo)) {
            try (Reader r = Files.newBufferedReader(externo, StandardCharsets.UTF_8)) {
                props.load(r);
            } catch (IOException e) {
                System.err.println("No se pudo leer " + externo.toAbsolutePath() + ": " + e.getMessage());
            }
        } else {
            copiarPorDefecto(externo);
        }
    }

    public static synchronized Configuracion get() {
        if (instancia == null) {
            instancia = new Configuracion();
        }
        return instancia;
    }

    private void cargarPorDefecto() {
        try (InputStream in = Configuracion.class.getResourceAsStream("/" + ARCHIVO)) {
            if (in != null) {
                props.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void copiarPorDefecto(Path destino) {
        try (InputStream in = Configuracion.class.getResourceAsStream("/" + ARCHIVO);
             OutputStream out = Files.newOutputStream(destino)) {
            if (in != null) {
                in.transferTo(out);
            }
        } catch (IOException e) {
            // No es grave: se siguen usando los valores por defecto en memoria
            System.err.println("No se pudo crear " + destino.toAbsolutePath() + ": " + e.getMessage());
        }
    }

    public String get(String clave, String porDefecto) {
        String v = props.getProperty(clave);
        return v == null || v.isBlank() ? porDefecto : v.trim();
    }

    public boolean getBoolean(String clave) {
        return Boolean.parseBoolean(get(clave, "false"));
    }

    /** Motor de base de datos configurado. */
    public ModoBaseDatos getModo() {
        return "h2".equalsIgnoreCase(get("db.modo", "mysql")) ? ModoBaseDatos.H2 : ModoBaseDatos.MYSQL;
    }

    public boolean isTemaOscuro() {
        return "oscuro".equalsIgnoreCase(get("ui.tema", "claro"));
    }
}
