/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Filtro que exige un token JWT válido en los endpoints protegidos y deja la sesión en la petición.
 */
package com.taller.satee_backend.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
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
public class JwtFilter extends HttpFilter {

    private static final String PREFIJO_BEARER = "Bearer ";

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Las peticiones preflight de CORS no llevan token
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String cabecera = request.getHeader("Authorization");
        if (cabecera == null || !cabecera.startsWith(PREFIJO_BEARER)) {
            rechazar(response, "Acceso denegado. Token faltante.");
            return;
        }

        UsuarioSesion sesion;
        try {
            sesion = JwtUtil.verificar(cabecera.substring(PREFIJO_BEARER.length()));
        } catch (JWTVerificationException e) {
            rechazar(response, "Token inválido o expirado.");
            return;
        }

        request.setAttribute(UsuarioSesion.ATRIBUTO, sesion);
        chain.doFilter(request, response);
    }

    private static void rechazar(HttpServletResponse response, String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"" + mensaje + "\"}");
    }
}
