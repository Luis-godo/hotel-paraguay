package py.hotelparaguay.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import py.hotelparaguay.config.Configuracion;
import py.hotelparaguay.config.ModoBaseDatos;

/**
 * Administra el {@link EntityManagerFactory} de toda la aplicación.
 * <p>
 * Mejora respecto a la versión original: el factory se crea UNA sola vez al iniciar
 * (crearlo es costoso) y se cierra al salir. Cada operación abre y cierra su propio
 * {@link EntityManager} de forma segura mediante {@link #enTransaccion} y {@link #consultar}.
 */
public final class JPAUtil {

    public static final String UNIDAD_PERSISTENCIA = "HotelParaguayPU";

    private static EntityManagerFactory factory;
    private static ModoBaseDatos modoActual;

    private JPAUtil() {}

    /** Inicia la conexión con el motor indicado. Lanza excepción si no se puede conectar. */
    public static synchronized void iniciar(ModoBaseDatos modo) {
        cerrar();
        Configuracion cfg = Configuracion.get();
        Map<String, Object> p = new HashMap<>();
        p.put("jakarta.persistence.jdbc.driver", modo.getDriver());
        if (modo == ModoBaseDatos.H2_MEMORIA) {
            p.put("jakarta.persistence.jdbc.url", "jdbc:h2:mem:hotel_test;DB_CLOSE_DELAY=-1");
            p.put("jakarta.persistence.jdbc.user", "sa");
            p.put("jakarta.persistence.jdbc.password", "");
            p.put("hibernate.hbm2ddl.auto", "create-drop");
        } else {
            String pre = modo.getPrefijo();
            p.put("jakarta.persistence.jdbc.url", cfg.get(pre + ".url", ""));
            p.put("jakarta.persistence.jdbc.user", cfg.get(pre + ".usuario", ""));
            p.put("jakarta.persistence.jdbc.password", cfg.get(pre + ".clave", ""));
        }
        p.put("hibernate.show_sql", String.valueOf(cfg.getBoolean("hibernate.show_sql")));

        factory = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA, p);
        // Forzar una conexión real para detectar errores ya mismo (y no en la primera consulta)
        consultar(em -> em.createNativeQuery("SELECT 1").getSingleResult());
        modoActual = modo;
    }

    public static synchronized void cerrar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
        factory = null;
        modoActual = null;
    }

    public static ModoBaseDatos getModoActual() {
        return modoActual;
    }

    private static EntityManagerFactory factory() {
        if (factory == null) {
            throw new IllegalStateException("La base de datos no fue iniciada. Llame a JPAUtil.iniciar().");
        }
        return factory;
    }

    /** Ejecuta un trabajo dentro de una transacción; hace rollback automático si algo falla. */
    public static <R> R enTransaccion(Function<EntityManager, R> trabajo) {
        EntityManager em = factory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = trabajo.apply(em);
            tx.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public static void ejecutarEnTransaccion(Consumer<EntityManager> trabajo) {
        enTransaccion(em -> {
            trabajo.accept(em);
            return null;
        });
    }

    /** Ejecuta una consulta de solo lectura. */
    public static <R> R consultar(Function<EntityManager, R> consulta) {
        EntityManager em = factory().createEntityManager();
        try {
            return consulta.apply(em);
        } finally {
            em.close();
        }
    }
}
