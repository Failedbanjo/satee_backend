package com.taller.satee_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.taller.satee_backend.dto.DiagnosticoRequest;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.security.UsuarioSesion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EquipoServiceTest {

    private static final UsuarioSesion PROPIETARIO = new UsuarioSesion("daniel", "PROPIETARIO");
    private static final UsuarioSesion TECNICO = new UsuarioSesion("tecnico1", "TECNICO");

    private Fakes.EquipoDAOEnMemoria equipos;
    private Fakes.RepuestoDAOEnMemoria repuestos;
    private EquipoService servicio;

    @BeforeEach
    void preparar() {
        equipos = new Fakes.EquipoDAOEnMemoria();
        repuestos = new Fakes.RepuestoDAOEnMemoria();
        InventarioService inventario = new InventarioService(repuestos, new Fakes.HistorialDAOEnMemoria());
        servicio = new EquipoService(equipos, inventario);
        repuestos.guardar(Fakes.repuesto("RAM", 20, 30, 4));
    }

    @Test
    void registrarDejaElEquipoIngresado() {
        Equipo equipo = Fakes.equipo("1723179071", "tecnico1");

        servicio.registrar(equipo);

        assertEquals("INGRESADO", equipo.getEstado());
    }

    @Test
    void rechazaCedulaDelClienteInvalida() {
        assertThrows(NegocioException.class, () -> servicio.registrar(Fakes.equipo("1234567890", "tecnico1")));
    }

    @Test
    void instalacionQuedaReparadaYSumaElRepuesto() {
        DiagnosticoRequest solicitud = new DiagnosticoRequest();
        solicitud.equipo = Fakes.equipo("1723179071", "tecnico1");
        solicitud.idRepuesto = 1;
        solicitud.cantidad = 2;

        servicio.registrarInstalacion(solicitud);

        assertEquals("REPARADO", solicitud.equipo.getEstado());
        assertEquals(80, solicitud.equipo.getCostoAproximado());
        assertEquals(2, repuestos.buscarPorId(1).orElseThrow().getStock());
    }

    @Test
    void diagnosticoDeUnEquipoInexistenteDa404() {
        DiagnosticoRequest solicitud = new DiagnosticoRequest();
        solicitud.equipo = Fakes.equipo("1723179071", "tecnico1");

        assertThrows(NoEncontradoException.class, () -> servicio.actualizarDiagnostico(42, solicitud));
    }

    @Test
    void elAlcanceDelListadoSaleDelToken() {
        servicio.listar(null, null, PROPIETARIO);
        assertEquals("todos", equipos.ultimaConsulta);

        servicio.listar("personal", null, PROPIETARIO);
        assertEquals("tecnico:daniel", equipos.ultimaConsulta);

        servicio.listar(null, null, TECNICO);
        assertEquals("tecnico:tecnico1", equipos.ultimaConsulta);

        servicio.listar(null, "ana", TECNICO);
        assertEquals("buscar:ana:tecnico1", equipos.ultimaConsulta);

        servicio.listar(null, "ana", PROPIETARIO);
        assertEquals("buscar:ana:null", equipos.ultimaConsulta);
    }
}
