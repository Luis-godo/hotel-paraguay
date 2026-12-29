package py.hotelparaguay.dao;

import java.util.List;
import java.util.Optional;

import py.hotelparaguay.util.JPAUtil;

/**
 * DAO genérico con las operaciones CRUD comunes a todas las entidades.
 *
 * @param <T>  tipo de la entidad
 * @param <ID> tipo de la clave primaria
 */
public abstract class GenericDAO<T, ID> {

    private final Class<T> clase;

    protected GenericDAO(Class<T> clase) {
        this.clase = clase;
    }

    /** Inserta una entidad nueva y la devuelve con su id generado. */
    public T guardar(T entidad) {
        return JPAUtil.enTransaccion(em -> {
            em.persist(entidad);
            return entidad;
        });
    }

    /** Actualiza una entidad existente. */
    public T actualizar(T entidad) {
        return JPAUtil.enTransaccion(em -> em.merge(entidad));
    }

    public Optional<T> buscar(ID id) {
        return Optional.ofNullable(JPAUtil.consultar(em -> em.find(clase, id)));
    }

    /** Elimina por id. Devuelve {@code false} si no existía. */
    public boolean eliminar(ID id) {
        return JPAUtil.enTransaccion(em -> {
            T e = em.find(clase, id);
            if (e == null) {
                return false;
            }
            em.remove(e);
            return true;
        });
    }

    public List<T> listarTodos() {
        return JPAUtil.consultar(em ->
                em.createQuery("SELECT e FROM " + clase.getSimpleName() + " e", clase).getResultList());
    }

    public long contar() {
        return JPAUtil.consultar(em ->
                em.createQuery("SELECT COUNT(e) FROM " + clase.getSimpleName() + " e", Long.class)
                        .getSingleResult());
    }
}
