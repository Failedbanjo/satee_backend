/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Acceso a datos del inventario de bodega.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Repuesto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RepuestoDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional(Transactional.TxType.MANDATORY)
    public void guardar(Repuesto repuesto) {
        em.persist(repuesto);
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public void eliminar(Repuesto repuesto) {
        em.remove(em.contains(repuesto) ? repuesto : em.merge(repuesto));
    }

    public Optional<Repuesto> buscarPorId(int id) {
        return Optional.ofNullable(em.find(Repuesto.class, id));
    }

    public List<Repuesto> obtenerTodos() {
        return em.createQuery("SELECT r FROM Repuesto r ORDER BY r.id DESC", Repuesto.class).getResultList();
    }
}
