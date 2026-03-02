/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: Data Access Object para la entidad Factura.
 * Maneja la persistencia y consulta de los cobros realizados en el sistema.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Factura;
import com.taller.satee_backend.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class FacturaDAO {

    public void guardar(Factura factura) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(factura);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Factura> listarTodas() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Ordenamos por ID descendente para que la más reciente salga primero
            return em.createQuery("SELECT f FROM Factura f ORDER BY f.id DESC", Factura.class).getResultList();
        } finally {
            em.close();
        }
    }
}