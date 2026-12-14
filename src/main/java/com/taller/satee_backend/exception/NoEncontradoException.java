/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: El recurso solicitado no existe (HTTP 404).
 */
package com.taller.satee_backend.exception;

import jakarta.ws.rs.core.Response;

public class NoEncontradoException extends ApiException {

    public NoEncontradoException(String mensaje) {
        super(Response.Status.NOT_FOUND, mensaje);
    }
}
