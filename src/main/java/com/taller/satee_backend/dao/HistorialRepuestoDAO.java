/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Acceso a datos del historial de repuestos consumidos por cada equipo.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.HistorialRepuesto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class HistorialRepuestoDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional(Transactional.TxType.MANDATORY)
    public void guardar(HistorialRepuesto historial) {
        em.persist(historial);
    }

    public List<HistorialRepuesto> buscarPorEquipo(int equipoId) {
        return em.createQuery("SELECT h FROM HistorialRepuesto h WHERE h.equipoId = :equipoId ORDER BY h.id ASC",
                        HistorialRepuesto.class)
                .setParameter("equipoId", equipoId)
                .getResultList();
    }

    public List<HistorialRepuesto> obtenerTodos() {
        return em.createQuery("SELECT h FROM HistorialRepuesto h ORDER BY h.id DESC", HistorialRepuesto.class)
                .getResultList();
    }
}
