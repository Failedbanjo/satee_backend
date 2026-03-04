/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Filtro CORS restrictivo para producción.
 * Protege la API limitando el acceso solo al dominio oficial del frontend.
 */
package com.taller.satee_backend.config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class CorsFilter implements Filter {

    // Cambia esto si tu URL de Render del Frontend cambia en el futuro
    private static final String ORIGEN_PERMITIDO = "https://satee-soporte-pcbt.onrender.com";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        // 1. RESTRICCIÓN DE ORIGEN: Solo tu React en Render puede entrar
        response.setHeader("Access-Control-Allow-Origin", ORIGEN_PERMITIDO);

        // 2. SEGURIDAD DE CABECERAS: Permitimos específicamente Authorization para el flujo de JWT
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers", "Origin, Content-Type, Accept, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Allow-Credentials", "true");

        // 3. CACHÉ DE PREFLIGHT: Optimiza la velocidad de las peticiones en la nube al recordar permisos por 1 hora
        response.setHeader("Access-Control-Max-Age", "3600");

        // 4. MANEJO DE PETICIONES PREFLIGHT (OPTIONS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            // Respondemos con OK para confirmar los permisos al navegador
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(req, res);
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}