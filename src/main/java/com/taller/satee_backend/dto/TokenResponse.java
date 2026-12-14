/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Sesión emitida tras un login correcto.
 */
package com.taller.satee_backend.dto;

public class TokenResponse {

    private final String token;
    private final String username;
    private final String rol;

    public TokenResponse(String token, String username, String rol) {
        this.token = token;
        this.username = username;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public String getRol() {
        return rol;
    }
}
