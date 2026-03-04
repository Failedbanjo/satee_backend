/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Controlador de equipos con captura de errores de validación.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.model.Equipo;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/equipos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EquipoResource {

    @Inject
    private EquipoDAO dao;

    @POST
    public Response registrarEquipo(Equipo nuevoEquipo) {
        try {
            nuevoEquipo.setEstado("INGRESADO");
            dao.guardar(nuevoEquipo);
            return Response.status(Response.Status.CREATED).entity("{\"mensaje\":\"Equipo registrado\"}").build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Error de validación de cédula o serie duplicada
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Fallo interno\"}").build();
        }
    }

    @GET
    public Response listarEquipos(@QueryParam("modo") String modo, @QueryParam("tecnico") String tecnico,
                                  @QueryParam("rol") String rol, @QueryParam("q") String q) {
        try {
            List<Equipo> lista;
            if (q != null && !q.trim().isEmpty()) {
                lista = dao.buscarEquipos(q, rol, tecnico);
            } else {
                lista = ("PROPIETARIO".equals(rol) && !"personal".equals(modo)) ? dao.obtenerTodos() : dao.obtenerPorTecnico(tecnico);
            }
            return Response.ok(lista).build();
        } catch (Exception e) {
            return Response.serverError().build();
        }
    }
}