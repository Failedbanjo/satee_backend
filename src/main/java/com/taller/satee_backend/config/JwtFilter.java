/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Filtro de seguridad que valida el token JWT en cada petición.
 * Protege los endpoints sensibles verificando la firma y expiración del token.
 */
package com.taller.satee_backend.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter(urlPatterns = {
        "/api/inventario/*",
        "/api/equipos/*",
        "/api/facturacion/*",
        "/api/usuarios/*",
        "/api/historial/*"
})
public class JwtFilter implements Filter {

    private static final String SECRET = System.getenv("JWT_SECRET");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // 1. Permitir peticiones OPTIONS (CORS Preflight) sin validar token
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        // 2. Extraer el encabezado Authorization
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Acceso denegado. Token faltante.\"}");
            return;
        }

        try {
            // 3. Validar el Token
            String token = authHeader.substring(7); // Quitar el prefijo "Bearer "
            String claveFirma = (SECRET != null) ? SECRET : "clave_temporal_desarrollo_123";

            Algorithm algorithm = Algorithm.HMAC256(claveFirma);
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer("SATEE_API")
                    .build();

            DecodedJWT jwt = verifier.verify(token);

            // 4. (Opcional) Puedes meter datos del usuario en el request para usarlos luego
            request.setAttribute("username", jwt.getSubject());
            request.setAttribute("rol", jwt.getClaim("rol").asString());

            chain.doFilter(req, res); // Continuar hacia el Resource solicitado

        } catch (Exception e) {
            // Si el token expiró o fue manipulado
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Token inválido o expirado.\"}");
        }
    }

    @Override public void init(FilterConfig filterConfig) throws ServletException {}
    @Override public void destroy() {}
}