/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Filtro CORS: permite el acceso desde el dominio oficial y desde los entornos de desarrollo local.
 */
package com.taller.satee_backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class CorsFilter extends HttpFilter {

    /** Orígenes permitidos: Vite, Expo web, React y el frontend publicado en Render. */
    private static final Set<String> ORIGENES_PERMITIDOS = Set.of(
            "http://localhost:3000",
            "http://localhost:5173",
            "http://localhost:8081",
            "https://satee-soporte-pcbt.onrender.com"
    );

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String origen = request.getHeader("Origin");
        if (origen != null && ORIGENES_PERMITIDOS.contains(origen)) {
            response.setHeader("Access-Control-Allow-Origin", origen);
            response.setHeader("Vary", "Origin");
        }
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers", "origin, content-type, accept, authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");

        // La petición preflight del navegador se responde aquí sin llegar a la API
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        chain.doFilter(request, response);
    }
}
