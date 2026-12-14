/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Excepción base de la API: lleva el código HTTP y un mensaje legible para el cliente.
 */
package com.taller.satee_backend.exception;

import jakarta.ws.rs.core.Response;

public class ApiException extends RuntimeException {

    private final Response.Status estado;

    public ApiException(Response.Status estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public Response.Status getEstado() {
        return estado;
    }
}
