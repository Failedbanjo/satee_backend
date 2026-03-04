/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: DAO de Equipos con validación de unicidad de serie y cédula.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.util.ValidadorCedula;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@RequestScoped
public class EquipoDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional
    public void guardar(Equipo equipo) {
        // 1. Validar cédula del cliente
        if (!ValidadorCedula.validar(equipo.getCedulaCliente())) {
            throw new IllegalArgumentException("Cédula del cliente inválida.");
        }

        // 2. Validar que la serie no esté repetida en el taller
        Long cuenta = em.createQuery("SELECT COUNT(e) FROM Equipo e WHERE e.serie = :s", Long.class)
                .setParameter("s", equipo.getSerie())
                .getSingleResult();

        if (cuenta > 0) {
            throw new IllegalStateException("Ya existe un equipo registrado con esa serie.");
        }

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