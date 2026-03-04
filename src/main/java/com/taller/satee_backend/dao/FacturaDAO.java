/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: DAO de Facturas con validación fiscal de identidad.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Factura;
import com.taller.satee_backend.util.ValidadorCedula;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@RequestScoped
public class FacturaDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional
    public void guardar(Factura factura) {
        // Validación fiscal antes de guardar
        if (!ValidadorCedula.validar(factura.getCedula())) {
            throw new IllegalArgumentException("No se puede emitir factura: Identificación inválida.");
        }

        if (factura.getTotal() <= 0) {
            throw new IllegalArgumentException("No se puede emitir una factura con total cero.");
        }

        em.persist(factura);
    }

    public List<Factura> listarTodas() {
        return em.createQuery("SELECT f FROM Factura f ORDER BY f.id DESC", Factura.class).getResultList();
    }
}