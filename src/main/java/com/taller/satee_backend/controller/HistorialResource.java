/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Endpoint para la consulta gerencial del consumo de inventario.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.HistorialRepuestoDAO;
import com.taller.satee_backend.model.HistorialRepuesto;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/historial")
@Produces(MediaType.APPLICATION_JSON)
public class HistorialResource {

    @Inject
    private HistorialRepuestoDAO historialDAO;

    @GET
    public Response obtenerAuditoriaGeneral() {
        try {
            List<HistorialRepuesto> registros = historialDAO.obtenerHistorialCompleto();
            return Response.ok(registros).build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Fallo al procesar el historial\"}").build();
        }
    }
}