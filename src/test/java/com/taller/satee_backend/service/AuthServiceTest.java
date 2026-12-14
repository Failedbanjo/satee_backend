package com.taller.satee_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taller.satee_backend.dto.TokenResponse;
import com.taller.satee_backend.exception.CredencialesInvalidasException;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.security.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private Fakes.UsuarioDAOEnMemoria usuarios;
    private AuthService servicio;

    @BeforeEach
    void preparar() {
        usuarios = new Fakes.UsuarioDAOEnMemoria();
        usuarios.guardar(Fakes.usuario("daniel", "PROPIETARIO", PasswordUtil.cifrar("satee246")));
        servicio = new AuthService(usuarios);
    }

    @Test
    void loginCorrectoDevuelveTokenYRol() {
        TokenResponse sesion = servicio.iniciarSesion("daniel", "satee246");

        assertEquals("daniel", sesion.getUsername());
        assertEquals("PROPIETARIO", sesion.getRol());
        assertTrue(sesion.getToken().split("\\.").length == 3);
    }

    @Test
    void loginRechazaClaveIncorrectaUsuarioInactivoYDatosVacios() {
        assertThrows(CredencialesInvalidasException.class, () -> servicio.iniciarSesion("daniel", "mala"));
        assertThrows(CredencialesInvalidasException.class, () -> servicio.iniciarSesion(null, null));

        usuarios.buscarPorUsername("daniel").orElseThrow().setEstado("INACTIVO");
        assertThrows(CredencialesInvalidasException.class, () -> servicio.iniciarSesion("daniel", "satee246"));
    }

    @Test
    void setupReactivaAlAdministradorYRestableceSuClave() {
        Usuario admin = usuarios.buscarPorUsername("daniel").orElseThrow();
        admin.setEstado("INACTIVO");
        admin.setPassword(PasswordUtil.cifrar("olvidada"));

        servicio.configurarAdministrador();

        assertEquals("ACTIVO", admin.getEstado());
        assertTrue(PasswordUtil.coincide("satee246", admin.getPassword()));
    }

    @Test
    void setupCreaAlAdministradorSiNoExiste() {
        AuthService vacio = new AuthService(new Fakes.UsuarioDAOEnMemoria());

        assertEquals("¡Administrador creado con éxito!", vacio.configurarAdministrador());
    }

    @Test
    void laClaveTemporalTieneOchoCaracteres() {
        assertEquals(8, AuthService.generarClaveTemporal().length());
    }
}
