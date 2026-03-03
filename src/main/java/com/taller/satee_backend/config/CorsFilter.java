/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Filtro global para habilitar CORS (Cross-Origin Resource Sharing).
 * Corregido para la nueva URL de producción en Render.
 */
package com.taller.satee_backend.config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        // 1. URL EXACTA
        response.setHeader("Access-Control-Allow-Origin", "https://satee-soporte-pcbt.onrender.com");

        // 2. Configuración de confianza y métodos
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");

        // Agregamos 'X-Requested-With' y 'Authorization' explícitamente por si usas tokens en el futuro
        response.setHeader("Access-Control-Allow-Headers", "Origin, Content-Type, Accept, Authorization, X-Requested-With");

        // 3. Tiempo de caché para la respuesta Preflight
        response.setHeader("Access-Control-Max-Age", "3600");

        // 4. Manejo de peticiones Preflight (OPTIONS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_ACCEPTED); // SC_ACCEPTED (202) o SC_OK (200) funcionan bien
            return;
        }

        chain.doFilter(req, res);
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}