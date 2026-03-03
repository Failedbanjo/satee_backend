/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: Data Access Object para la entidad Factura.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Factura;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@RequestScoped // <-- Agregado para CDI
public class FacturaDAO {

    @PersistenceContext(unitName = "TallerPU") // <-- Conexión automática de WildFly
    private EntityManager em;

    @Transactional // <-- Transacción manejada por el servidor
    public void guardar(Factura factura) {
        em.persist(factura);
    }

    public List<Factura> listarTodas() {
        // Ordenamos por ID descendente para que la más reciente salga primero
        return em.createQuery("SELECT f FROM Factura f ORDER BY f.id DESC", Factura.class).getResultList();
    }
}