/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Regla de negocio incumplida o dato inválido (HTTP 400).
 */
package com.taller.satee_backend.exception;

import jakarta.ws.rs.core.Response;

public class NegocioException extends ApiException {

    public NegocioException(String mensaje) {
        super(Response.Status.BAD_REQUEST, mensaje);
    }
}
