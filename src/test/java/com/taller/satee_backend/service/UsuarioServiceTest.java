package com.taller.satee_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taller.satee_backend.dto.UsuarioResponse;
import com.taller.satee_backend.exception.AccesoDenegadoException;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.security.PasswordUtil;
import com.taller.satee_backend.security.UsuarioSesion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UsuarioServiceTest {

    private Fakes.UsuarioDAOEnMemoria usuarios;
    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        usuarios = new Fakes.UsuarioDAOEnMemoria();
        usuarios.guardar(Fakes.usuario("daniel", "PROPIETARIO", PasswordUtil.cifrar("satee246")));
        servicio = new UsuarioService(usuarios);
    }

    @Test
    void registraEmpleadoActivoConClaveCifrada() {
        Usuario nuevo = Fakes.usuario("tecnico1", "TECNICO", "clave123");
        nuevo.setEstado(null);

        servicio.registrar(nuevo);

        assertEquals("ACTIVO", nuevo.getEstado());
        assertTrue(PasswordUtil.coincide("clave123", nuevo.getPassword()));
    }

    @Test
    void elEmpleadoNuevoSiempreEsTecnicoAunquePidaSerPropietario() {
        Usuario intruso = Fakes.usuario("nuevoadmin", "PROPIETARIO", "clave123");

        servicio.registrar(intruso);

        assertEquals("TECNICO", intruso.getRol());
    }

    @Test
    void rechazaCedulaInvalidaUsuarioRepetidoYClaveCorta() {
        Usuario cedulaMala = Fakes.usuario("t2", "TECNICO", "clave123");
        cedulaMala.setCedula("1234567890");
        assertThrows(NegocioException.class, () -> servicio.registrar(cedulaMala));

        assertThrows(NegocioException.class, () -> servicio.registrar(Fakes.usuario("daniel", "TECNICO", "clave123")));
        assertThrows(NegocioException.class, () -> servicio.registrar(Fakes.usuario("t3", "TECNICO", "123")));
    }

    @Test
    void elListadoNoExponeLaContrasena() throws Exception {
        assertEquals(1, servicio.listar().size());
        assertThrows(NoSuchMethodException.class, () -> UsuarioResponse.class.getMethod("getPassword"));
    }

    @Test
    void inhabilitaTecnicosPeroNoPropietarios() {
        servicio.registrar(Fakes.usuario("tecnico1", "TECNICO", "clave123"));

        servicio.inhabilitar(2);

        assertEquals("INACTIVO", usuarios.buscarPorId(2).orElseThrow().getEstado());
        assertThrows(NegocioException.class, () -> servicio.inhabilitar(1));
        assertThrows(NoEncontradoException.class, () -> servicio.inhabilitar(99));
    }

    @Test
    void soloSePuedeCambiarLaClavePropia() {
        UsuarioSesion otro = new UsuarioSesion("tecnico1", "TECNICO");
        assertThrows(AccesoDenegadoException.class,
                () -> servicio.cambiarPassword("daniel", "satee246", "nueva123", otro));

        UsuarioSesion propia = new UsuarioSesion("daniel", "PROPIETARIO");
        assertThrows(NegocioException.class, () -> servicio.cambiarPassword("daniel", "mala", "nueva123", propia));

        servicio.cambiarPassword("daniel", "satee246", "nueva123", propia);
        assertTrue(PasswordUtil.coincide("nueva123", usuarios.buscarPorId(1).orElseThrow().getPassword()));
    }
}
