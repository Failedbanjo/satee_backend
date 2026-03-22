/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: DAO para persistir y consultar el historial de consumo de bodega.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.HistorialRepuesto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@RequestScoped
public class HistorialRepuestoDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional
    public void guardar(HistorialRepuesto historial) {
        em.persist(historial);
    }

    public List<HistorialRepuesto> buscarPorEquipo(int equipoId) {
        return em.createQuery("SELECT h FROM HistorialRepuesto h WHERE h.equipoId = :eqId ORDER BY h.id ASC", HistorialRepuesto.class)
                .setParameter("eqId", equipoId)
                .getResultList();
    }

    // NUEVO MÉTODO: Obtener todo el registro de salidas para auditoría
    public List<HistorialRepuesto> obtenerHistorialCompleto() {
        return em.createQuery("SELECT h FROM HistorialRepuesto h ORDER BY h.id DESC", HistorialRepuesto.class).getResultList();
    }
}