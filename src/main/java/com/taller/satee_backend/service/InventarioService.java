/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Reglas del inventario de bodega: márgenes, stock, consumo de repuestos y auditoría.
 */
package com.taller.satee_backend.service;

import com.taller.satee_backend.dao.HistorialRepuestoDAO;
import com.taller.satee_backend.dao.RepuestoDAO;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.HistorialRepuesto;
import com.taller.satee_backend.model.Repuesto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class InventarioService {

    private final RepuestoDAO repuestoDAO;
    private final HistorialRepuestoDAO historialDAO;

    @Inject
    public InventarioService(RepuestoDAO repuestoDAO, HistorialRepuestoDAO historialDAO) {
        this.repuestoDAO = repuestoDAO;
        this.historialDAO = historialDAO;
    }

    /** Requerido por CDI para crear el proxy del bean. */
    protected InventarioService() {
        this(null, null);
    }

    public List<Repuesto> listar() {
        return repuestoDAO.obtenerTodos();
    }

    public List<HistorialRepuesto> obtenerAuditoria() {
        return historialDAO.obtenerTodos();
    }

    public List<HistorialRepuesto> obtenerConsumoDeEquipo(int equipoId) {
        return historialDAO.buscarPorEquipo(equipoId);
    }

    @Transactional
    public Repuesto registrar(Repuesto repuesto) {
        if (repuesto == null) {
            throw new NegocioException("Faltan los datos del componente");
        }
        if (repuesto.getPrecioPublico() <= repuesto.getPrecioProveedor()) {
            throw new NegocioException("El precio público debe ser mayor al precio de costo.");
        }
        repuesto.setId(0);
        repuesto.setMargenGanancia(repuesto.getPrecioPublico() - repuesto.getPrecioProveedor());
        repuestoDAO.guardar(repuesto);
        return repuesto;
    }

    @Transactional
    public void eliminar(int id) {
        repuestoDAO.eliminar(buscar(id));
    }

    @Transactional
    public void reponerStock(int id, int cantidad) {
        if (cantidad <= 0) {
            throw new NegocioException("La cantidad a reponer debe ser mayor a 0.");
        }
        Repuesto repuesto = buscar(id);
        repuesto.setStock(repuesto.getStock() + cantidad);
    }

    /**
     * Descuenta del stock las unidades instaladas en un equipo y deja constancia en el historial.
     * Debe llamarse dentro de la transacción de quien registra el equipo.
     *
     * @return costo total de los repuestos consumidos (precio al público por cantidad)
     */
    @Transactional(Transactional.TxType.MANDATORY)
    public double consumir(int idRepuesto, int cantidad, int equipoId) {
        Repuesto repuesto = buscar(idRepuesto);
        if (repuesto.getStock() < cantidad) {
            throw new NegocioException("Stock insuficiente (" + repuesto.getStock() + " disponibles) de: "
                    + repuesto.getNombreRepuesto());
        }
        repuesto.setStock(repuesto.getStock() - cantidad);

        double subtotal = repuesto.getPrecioPublico() * cantidad;
        HistorialRepuesto historial = new HistorialRepuesto();
        historial.setEquipoId(equipoId);
        historial.setNombreRepuesto(repuesto.getNombreRepuesto());
        historial.setCantidad(cantidad);
        historial.setPrecioUnitario(repuesto.getPrecioPublico());
        historial.setSubtotal(subtotal);
        historialDAO.guardar(historial);
        return subtotal;
    }

    private Repuesto buscar(int id) {
        return repuestoDAO.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("El componente no existe"));
    }
}
