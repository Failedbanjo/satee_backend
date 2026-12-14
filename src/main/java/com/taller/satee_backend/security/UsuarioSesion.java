/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Datos del usuario autenticado, extraídos del token JWT.
 */
package com.taller.satee_backend.security;

import com.taller.satee_backend.constantes.Roles;
import jakarta.servlet.http.HttpServletRequest;

public class UsuarioSesion {

    /** Nombre del atributo de la petición donde JwtFilter deja la sesión. */
    public static final String ATRIBUTO = "satee.usuarioSesion";

    private final String username;
    private final String rol;

    public UsuarioSesion(String username, String rol) {
        this.username = username;
        this.rol = rol;
    }

    /** Sesión de la petición actual, o null si la ruta no pasó por JwtFilter. */
    public static UsuarioSesion desde(HttpServletRequest request) {
        return (UsuarioSesion) request.getAttribute(ATRIBUTO);
    }

    public String getUsername() {
        return username;
    }

    public String getRol() {
        return rol;
    }

    public boolean esPropietario() {
        return Roles.PROPIETARIO.equals(rol);
    }
}
