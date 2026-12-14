package com.taller.satee_backend.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.auth0.jwt.exceptions.JWTVerificationException;
import org.junit.jupiter.api.Test;

class JwtUtilTest {

    @Test
    void elTokenGeneradoSeVerificaConSusDatos() {
        UsuarioSesion sesion = JwtUtil.verificar(JwtUtil.generarToken("daniel", "PROPIETARIO"));

        assertEquals("daniel", sesion.getUsername());
        assertTrue(sesion.esPropietario());
    }

    @Test
    void rechazaUnTokenAlterado() {
        String token = JwtUtil.generarToken("tecnico1", "TECNICO");
        String alterado = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JWTVerificationException.class, () -> JwtUtil.verificar(alterado));
    }
}
