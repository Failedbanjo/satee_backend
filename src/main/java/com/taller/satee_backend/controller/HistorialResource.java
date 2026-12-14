/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Endpoint gerencial de auditoría: consumo de repuestos de todo el taller.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.model.HistorialRepuesto;
import com.taller.satee_backend.security.SoloPropietario;
import com.taller.satee_backend.service.InventarioService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/historial")
@Produces(MediaType.APPLICATION_JSON)
public class HistorialResource {

    @Inject
    private InventarioService inventarioService;

    @GET
    @SoloPropietario
    public List<HistorialRepuesto> obtenerAuditoriaGeneral() {
        return inventarioService.obtenerAuditoria();
    }
}
