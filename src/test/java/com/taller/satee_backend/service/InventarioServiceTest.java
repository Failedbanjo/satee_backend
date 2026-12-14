package com.taller.satee_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Repuesto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventarioServiceTest {

    private Fakes.RepuestoDAOEnMemoria repuestos;
    private Fakes.HistorialDAOEnMemoria historial;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        repuestos = new Fakes.RepuestoDAOEnMemoria();
        historial = new Fakes.HistorialDAOEnMemoria();
        servicio = new InventarioService(repuestos, historial);
    }

    @Test
    void registraYCalculaElMargen() {
        Repuesto r = servicio.registrar(Fakes.repuesto("RAM 8GB", 20, 35, 5));

        assertEquals(15, r.getMargenGanancia());
    }

    @Test
    void rechazaPrecioPublicoMenorOIgualAlCosto() {
        assertThrows(NegocioException.class, () -> servicio.registrar(Fakes.repuesto("SSD", 40, 40, 1)));
    }

    @Test
    void reponeStockSoloConCantidadPositivaYRepuestoExistente() {
        servicio.registrar(Fakes.repuesto("SSD", 40, 60, 2));

        servicio.reponerStock(1, 3);

        assertEquals(5, repuestos.buscarPorId(1).orElseThrow().getStock());
        assertThrows(NegocioException.class, () -> servicio.reponerStock(1, 0));
        assertThrows(NoEncontradoException.class, () -> servicio.reponerStock(99, 1));
    }

    @Test
    void consumirDescuentaStockYRegistraHistorial() {
        servicio.registrar(Fakes.repuesto("Pantalla", 50, 80, 3));

        double costo = servicio.consumir(1, 2, 7);

        assertEquals(160, costo);
        assertEquals(1, repuestos.buscarPorId(1).orElseThrow().getStock());
        assertEquals(1, servicio.obtenerConsumoDeEquipo(7).size());
        assertThrows(NegocioException.class, () -> servicio.consumir(1, 5, 7));
    }

    @Test
    void eliminarUnRepuestoInexistenteDa404() {
        assertThrows(NoEncontradoException.class, () -> servicio.eliminar(5));
    }
}
