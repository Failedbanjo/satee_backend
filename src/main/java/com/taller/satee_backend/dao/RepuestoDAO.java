/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: DAO optimizado con JPAUtil para el manejo del inventario.
 * Gestiona la persistencia de los repuestos de forma transaccional.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Repuesto;
import com.taller.satee_backend.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class RepuestoDAO {
    public void guardar(Repuesto repuesto) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(repuesto);
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    public List<Repuesto> obtenerTodos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT r FROM Repuesto r ORDER BY r.id DESC", Repuesto.class).getResultList();
        } finally { em.close(); }
    }

    public void eliminar(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Repuesto r = em.find(Repuesto.class, id);
            if(r != null) em.remove(r);
            em.getTransaction().commit();
        } finally { em.close(); }
    }
}