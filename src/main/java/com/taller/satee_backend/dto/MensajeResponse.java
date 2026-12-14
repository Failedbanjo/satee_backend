/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Respuesta estándar de éxito sin datos: {"mensaje": "..."}.
 */
package com.taller.satee_backend.dto;

public class MensajeResponse {

    private final String mensaje;

    public MensajeResponse(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }
}
