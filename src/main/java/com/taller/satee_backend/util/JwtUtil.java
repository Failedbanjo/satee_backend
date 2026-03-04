/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Utilidad para la generación y firma de tokens JWT usando Auth0.
 */
package com.taller.satee_backend.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.util.Date;

public class JwtUtil {
    // Obtenemos la clave secreta desde las variables de entorno de Render
    private static final String SECRET = System.getenv("JWT_SECRET");
    private static final String ISSUER = "SATEE_API";

    public static String generarToken(String username, String rol) {
        // Validación preventiva si la variable no existe
        String claveFirma = (SECRET != null) ? SECRET : "clave_temporal_desarrollo_123";

        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(username)
                .withClaim("rol", rol)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 28800000)) // Expira en 8 horas
                .sign(Algorithm.HMAC256(claveFirma));
    }
}