package com.taller.satee_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Equipo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FacturacionServiceTest {

    private Fakes.EquipoDAOEnMemoria equipos;
    private FacturacionService servicio;

    @BeforeEach
    void preparar() {
        equipos = new Fakes.EquipoDAOEnMemoria();
        servicio = new FacturacionService(equipos);
    }

    @Test
    void soloSeEntreganEquiposReparados() {
        Equipo reparado = Fakes.equipo("1723179071", "t");
        reparado.setEstado("REPARADO");
        equipos.guardar(reparado);
        Equipo enTaller = Fakes.equipo("1723179071", "t");
        enTaller.setEstado("INGRESADO");
        equipos.guardar(enTaller);

        assertEquals(1, servicio.listarPendientesDeCobro().size());
        servicio.entregar(1);
        assertEquals("ENTREGADO", reparado.getEstado());
        assertThrows(NegocioException.class, () -> servicio.entregar(2));
        assertThrows(NoEncontradoException.class, () -> servicio.entregar(9));
    }

    @Test
    void sinCorreoNoSeIntentaElEnvio() {
        equipos.guardar(Fakes.equipo("1723179071", "t"));

        assertThrows(NegocioException.class, () -> servicio.enviarComprobante(1, " "));
    }

    @Test
    void elComprobanteEscapaLosDatosDelCliente() {
        Equipo equipo = Fakes.equipo("1723179071", "t");
        equipo.setNombresCliente("<script>");

        String html = FacturacionService.plantillaComprobante(equipo);

        assertFalse(html.contains("<script>"));
        assertTrue(html.contains("Total: $20.00"));
    }
}
