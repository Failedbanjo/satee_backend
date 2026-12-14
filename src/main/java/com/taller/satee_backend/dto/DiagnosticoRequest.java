/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Equipo a guardar y, opcionalmente, el repuesto de bodega que se le instala.
 */
package com.taller.satee_backend.dto;

import com.taller.satee_backend.model.Equipo;

public class DiagnosticoRequest {

    public Equipo equipo;
    public Integer idRepuesto;
    public Integer cantidad;

    /** Indica si la petición incluye un repuesto con una cantidad válida. */
    public boolean usaRepuesto() {
        return idRepuesto != null && cantidad != null && cantidad > 0;
    }
}
