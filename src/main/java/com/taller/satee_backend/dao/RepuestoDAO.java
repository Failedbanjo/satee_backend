/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: DAO para el manejo de Repuestos con validación de precios y stock.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Repuesto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@RequestScoped
public class RepuestoDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional
    public void guardar(Repuesto repuesto) {
        if (repuesto.getPrecioPublico() <= repuesto.getPrecioProveedor()) {
            throw new IllegalArgumentException("El precio público debe ser mayor al precio de costo.");
        }
        repuesto.setMargenGanancia(repuesto.getPrecioPublico() - repuesto.getPrecioProveedor());
        em.persist(repuesto);
    }

    public List<Repuesto> obtenerTodos() {
        return em.createQuery("SELECT r FROM Repuesto r ORDER BY r.id DESC", Repuesto.class).getResultList();
    }

    @Transactional
    public void eliminar(int id) {
        Repuesto r = em.find(Repuesto.class, id);
        if (r != null) {
            em.remove(r);
        }
    }

    // NUEVO: Para buscar el precio oficial en la base de datos
    public Repuesto buscarPorId(int id) {
        return em.find(Repuesto.class, id);
    }

    // NUEVO: Suma unidades al stock (reposición de bodega)
    @Transactional
    public void sumarStock(int id, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a reponer debe ser mayor a 0.");
        }
        Repuesto r = em.find(Repuesto.class, id);
        if (r == null) {
            throw new IllegalArgumentException("El componente no existe.");
        }
        r.setStock(r.getStock() + cantidad);
        em.merge(r);
    }

    // NUEVO: Resta el stock al usar un repuesto
    @Transactional
    public void restarStock(int id, int cantidad) {
        Repuesto r = em.find(Repuesto.class, id);
        if (r != null) {
            if (r.getStock() < cantidad) {
                throw new IllegalStateException("Stock insuficiente (" + r.getStock() + " disponibles) de: " + r.getNombreRepuesto());
            }
            r.setStock(r.getStock() - cantidad);
            em.merge(r);
        }
    }
}