/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Gestión de empleados con validaciones de negocio.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.model.Usuario;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    private UsuarioDAO dao;

    @GET
    public Response listarEmpleados() {
        return Response.ok(dao.obtenerTodos()).build();
    }

    @POST
    public Response registrarEmpleado(Usuario nuevo) {
        try {
            nuevo.setEstado("ACTIVO");
            dao.guardar(nuevo);
            return Response.status(Response.Status.CREATED).entity("{\"mensaje\":\"Empleado registrado\"}").build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            return Response.serverError().build();
        }
    }

    @PUT
    @Path("/{id}/despedir")
    public Response despedirEmpleado(@PathParam("id") int id) {
        dao.cambiarEstado(id, "INACTIVO");
        return Response.ok("{\"mensaje\":\"Estado actualizado\"}").build();
    }
}