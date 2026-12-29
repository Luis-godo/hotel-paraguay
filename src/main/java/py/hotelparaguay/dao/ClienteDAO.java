package py.hotelparaguay.dao;

import java.util.List;
import java.util.Optional;

import py.hotelparaguay.modelo.Cliente;
import py.hotelparaguay.util.JPAUtil;

public class ClienteDAO extends GenericDAO<Cliente, Integer> {

    public ClienteDAO() {
        super(Cliente.class);
    }

    @Override
    public List<Cliente> listarTodos() {
        return JPAUtil.consultar(em ->
                em.createQuery("SELECT c FROM Cliente c ORDER BY c.nombreTitular", Cliente.class)
                        .getResultList());
    }

    /** Busca por nombre, documento, teléfono o email (contiene, sin distinguir mayúsculas). */
    public List<Cliente> buscarPorTexto(String texto) {
        String patron = "%" + texto.trim().toLowerCase() + "%";
        return JPAUtil.consultar(em -> em.createQuery("""
                        SELECT c FROM Cliente c
                        WHERE LOWER(c.nombreTitular) LIKE :p
                           OR LOWER(c.nroDocumento) LIKE :p
                           OR LOWER(COALESCE(c.telefonoContacto, '')) LIKE :p
                           OR LOWER(COALESCE(c.email, '')) LIKE :p
                        ORDER BY c.nombreTitular""", Cliente.class)
                .setParameter("p", patron)
                .getResultList());
    }

    public Optional<Cliente> buscarPorDocumento(String nroDocumento) {
        return JPAUtil.consultar(em -> em.createQuery(
                        "SELECT c FROM Cliente c WHERE c.nroDocumento = :doc", Cliente.class)
                .setParameter("doc", nroDocumento)
                .getResultStream()
                .findFirst());
    }
}
