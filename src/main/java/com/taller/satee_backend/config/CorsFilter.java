/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 01/03/2026
 * descripción: Filtro global para habilitar CORS (Cross-Origin Resource Sharing).
 * Permite de forma segura que la aplicación React (Frontend) consuma la API
 * interceptando las peticiones Preflight (OPTIONS).
 */
package com.taller.satee_backend.config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*") // Esto intercepta absolutamente todo en el servidor
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        // 1. Permitimos tu URL de Render específicamente
        response.setHeader("Access-Control-Allow-Origin", "https://satee-soporte-pcbt.onrender.com");

        // 2. Cabeceras necesarias para que el navegador confíe en el servidor
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers", "origin, content-type, accept, authorization, x-requested-with");
        response.setHeader("Access-Control-Max-Age", "3600");

        // 3. Manejo de peticiones Preflight (OPTIONS)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return; // No seguimos con la cadena si es solo un chequeo de seguridad
        }

        chain.doFilter(req, res);
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}