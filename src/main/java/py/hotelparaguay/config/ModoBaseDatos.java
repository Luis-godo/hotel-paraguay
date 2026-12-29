package py.hotelparaguay.config;

/** Motores de base de datos soportados. */
public enum ModoBaseDatos {
    MYSQL("MySQL", "com.mysql.cj.jdbc.Driver", "mysql"),
    H2("H2 (modo demo)", "org.h2.Driver", "h2"),
    /** Base en memoria: se usa en las pruebas automáticas. */
    H2_MEMORIA("H2 en memoria", "org.h2.Driver", "h2");

    private final String descripcion;
    private final String driver;
    private final String prefijo;

    ModoBaseDatos(String descripcion, String driver, String prefijo) {
        this.descripcion = descripcion;
        this.driver = driver;
        this.prefijo = prefijo;
    }

    public String getDescripcion() { return descripcion; }
    public String getDriver() { return driver; }

    /** Prefijo de las claves en hotel.properties (mysql.url, h2.url, ...). */
    public String getPrefijo() { return prefijo; }
}
