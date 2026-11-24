/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Filtro CORS dinámico.
 * Protege la API permitiendo el acceso al dominio oficial y a entornos de desarrollo local.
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

        // 1. Capturamos la dirección desde donde el usuario intenta entrar
        String origenPeticion = request.getHeader("Origin");

        // 2. LISTA BLANCA: Permitimos local (React/Vite) y Producción (Render)
        if (origenPeticion != null && (
                origenPeticion.equals("http://localhost:3000") ||
                        origenPeticion.equals("http://localhost:5173") ||
                        origenPeticion.equals("http://localhost:8081") ||
                        origenPeticion.equals("https://satee-soporte-pcbt.onrender.com"))) {

            response.setHeader("Access-Control-Allow-Origin", origenPeticion);
        }

        // 3. SEGURIDAD DE CABECERAS
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers", "origin, content-type, accept, authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");

        // 4. Manejo de la petición "Pre-flight" de los navegadores
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            chain.doFilter(req, res);
        }
    }
}