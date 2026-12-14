/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Acceso a datos de equipos (órdenes de trabajo). Solo persistencia: las reglas viven en EquipoService.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Equipo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EquipoDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional(Transactional.TxType.MANDATORY)
    public void guardar(Equipo equipo) {
        em.persist(equipo);
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public Equipo actualizar(Equipo equipo) {
        return em.merge(equipo);
    }

    public Optional<Equipo> buscarPorId(int id) {
        return Optional.ofNullable(em.find(Equipo.class, id));
    }

    public List<Equipo> obtenerTodos() {
        return em.createQuery("SELECT e FROM Equipo e ORDER BY e.id DESC", Equipo.class).getResultList();
    }

    public List<Equipo> obtenerPorEstado(String estado) {
        return em.createQuery("SELECT e FROM Equipo e WHERE e.estado = :estado ORDER BY e.id DESC", Equipo.class)
                .setParameter("estado", estado)
                .getResultList();
    }

    public List<Equipo> obtenerPorTecnico(String tecnico) {
        return em.createQuery("SELECT e FROM Equipo e WHERE e.tecnicoAsignado = :tecnico ORDER BY e.id DESC", Equipo.class)
                .setParameter("tecnico", tecnico)
                .getResultList();
    }

    /**
     * Busca por cédula, nombres o apellidos del cliente.
     *
     * @param tecnico si no es null, limita la búsqueda a los equipos de ese técnico
     */
    public List<Equipo> buscar(String texto, String tecnico) {
        String jpql = "SELECT e FROM Equipo e WHERE (LOWER(e.cedulaCliente) LIKE :q"
                + " OR LOWER(e.nombresCliente) LIKE :q OR LOWER(e.apellidosCliente) LIKE :q)"
                + (tecnico != null ? " AND e.tecnicoAsignado = :tecnico" : "")
                + " ORDER BY e.id DESC";
        TypedQuery<Equipo> query = em.createQuery(jpql, Equipo.class)
                .setParameter("q", "%" + texto.trim().toLowerCase() + "%");
        if (tecnico != null) {
            query.setParameter("tecnico", tecnico);
        }
        return query.getResultList();
    }
}
