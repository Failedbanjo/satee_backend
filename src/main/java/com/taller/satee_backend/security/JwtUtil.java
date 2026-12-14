/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Generación y verificación de tokens JWT firmados con HMAC-256.
 */
package com.taller.satee_backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.taller.satee_backend.config.AppConfig;
import java.util.Date;

public final class JwtUtil {

    private static final String CLAIM_ROL = "rol";
    private static final Algorithm ALGORITMO = Algorithm.HMAC256(AppConfig.jwtSecret());
    private static final JWTVerifier VERIFICADOR = JWT.require(ALGORITMO)
            .withIssuer(AppConfig.JWT_EMISOR)
            .build();

    private JwtUtil() {
    }

    public static String generarToken(String username, String rol) {
        long ahora = System.currentTimeMillis();
        return JWT.create()
                .withIssuer(AppConfig.JWT_EMISOR)
                .withSubject(username)
                .withClaim(CLAIM_ROL, rol)
                .withIssuedAt(new Date(ahora))
                .withExpiresAt(new Date(ahora + AppConfig.JWT_DURACION_MS))
                .sign(ALGORITMO);
    }

    /**
     * Valida firma, emisor y expiración.
     *
     * @throws JWTVerificationException si el token no es válido o expiró
     */
    public static UsuarioSesion verificar(String token) {
        DecodedJWT jwt = VERIFICADOR.verify(token);
        return new UsuarioSesion(jwt.getSubject(), jwt.getClaim(CLAIM_ROL).asString());
    }
}
