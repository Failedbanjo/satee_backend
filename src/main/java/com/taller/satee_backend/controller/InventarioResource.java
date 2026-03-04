/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Endpoint de bodega con validación de márgenes de ganancia.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.RepuestoDAO;
import com.taller.satee_backend.model.Repuesto;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/inventario")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventarioResource {

    @Inject
    private RepuestoDAO dao;

    @GET
    public Response obtenerInventario() {
        return Response.ok(dao.obtenerTodos()).build();
    }

    @POST
    public Response agregarRepuesto(Repuesto r) {
        try {
            dao.guardar(r);
            return Response.status(Response.Status.CREATED).entity(r).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            return Response.serverError().build();
        }
    }
}