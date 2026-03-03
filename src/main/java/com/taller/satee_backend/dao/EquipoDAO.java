/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: DAO de Equipos para la gestión del ciclo de vida de las reparaciones.
 * Soporta búsquedas globales para el propietario y filtradas para los técnicos.
 * Refactorizado a Jakarta EE (CDI y EntityManager inyectado).
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Equipo;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@RequestScoped // <-- Permite que WildFly inyecte este DAO donde se necesite
public class EquipoDAO {

    @PersistenceContext(unitName = "TallerPU") // <-- WildFly maneja la conexión
    private EntityManager em;

    @Transactional // <-- WildFly maneja la transacción (begin y commit) automáticamente
    public void guardar(Equipo equipo) {
        em.persist(equipo);
    }

    public Equipo buscarPorId(int id) {
        return em.find(Equipo.class, id);
    }

    @Transactional
    public void actualizar(Equipo equipo) {
        em.merge(equipo);
    }

    public List<Equipo> obtenerTodos() {
        return em.createQuery("SELECT e FROM Equipo e ORDER BY e.id DESC", Equipo.class).getResultList();
    }

    public List<Equipo> obtenerPorTecnico(String tecnicoAsignado) {
        return em.createQuery("SELECT e FROM Equipo e WHERE e.tecnicoAsignado = :tecnico ORDER BY e.id DESC", Equipo.class)
                .setParameter("tecnico", tecnicoAsignado)
                .getResultList();
    }

    public List<Equipo> buscarEquipos(String busqueda, String rol, String tecnicoAsignado) {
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
    }
}