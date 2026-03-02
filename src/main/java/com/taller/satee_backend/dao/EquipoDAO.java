/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: DAO de Equipos para la gestión del ciclo de vida de las reparaciones.
 * Soporta búsquedas globales para el propietario y filtradas para los técnicos.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class EquipoDAO {

    public void guardar(Equipo equipo) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(equipo);
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    public Equipo buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.find(Equipo.class, id);
        } finally { em.close(); }
    }

    public void actualizar(Equipo equipo) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(equipo);
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    public List<Equipo> obtenerTodos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT e FROM Equipo e ORDER BY e.id DESC", Equipo.class).getResultList();
        } finally { em.close(); }
    }

    public List<Equipo> obtenerPorTecnico(String tecnicoAsignado) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT e FROM Equipo e WHERE e.tecnicoAsignado = :tecnico ORDER BY e.id DESC", Equipo.class)
                    .setParameter("tecnico", tecnicoAsignado)
                    .getResultList();
        } finally { em.close(); }
    }

    public List<Equipo> buscarEquipos(String busqueda, String rol, String tecnicoAsignado) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT e FROM Equipo e WHERE (LOWER(e.cedulaCliente) LIKE LOWER(:q) OR LOWER(e.nombresCliente) LIKE LOWER(:q) OR LOWER(e.apellidosCliente) LIKE LOWER(:q))";
            if (!"PROPIETARIO".equals(rol)) {
                jpql += " AND e.tecnicoAsignado = :tecnico";
            }
            jpql += " ORDER BY e.id DESC";

            var query = em.createQuery(jpql, Equipo.class).setParameter("q", "%" + busqueda + "%");

            if (!"PROPIETARIO".equals(rol)) {
                query.setParameter("tecnico", tecnicoAsignado);
            }
            return query.getResultList();
        } finally { em.close(); }
    }
}