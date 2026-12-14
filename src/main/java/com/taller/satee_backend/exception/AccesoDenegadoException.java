/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: El usuario autenticado no tiene permiso para la operación (HTTP 403).
 */
package com.taller.satee_backend.exception;

import jakarta.ws.rs.core.Response;

public class AccesoDenegadoException extends ApiException {

    public AccesoDenegadoException(String mensaje) {
        super(Response.Status.FORBIDDEN, mensaje);
    }
}
