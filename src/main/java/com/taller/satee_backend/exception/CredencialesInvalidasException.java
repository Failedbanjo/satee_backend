/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Usuario o contraseña incorrectos (HTTP 401).
 */
package com.taller.satee_backend.exception;

import jakarta.ws.rs.core.Response;

public class CredencialesInvalidasException extends ApiException {

    public CredencialesInvalidasException() {
        super(Response.Status.UNAUTHORIZED, "Credenciales incorrectas");
    }
}
