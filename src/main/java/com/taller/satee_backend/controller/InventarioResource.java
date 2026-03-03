/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: Endpoint REST para la gestión de la bodega del taller.
 * Expone métodos para agregar repuestos (calculando márgenes automáticamente)
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.RepuestoDAO;
import com.taller.satee_backend.model.Repuesto;
import jakarta.inject.Inject; // <-- IMPORTACIÓN PARA CDI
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
        r.setMargenGanancia(r.getPrecioPublico() - r.getPrecioProveedor());
        dao.guardar(r);
        return Response.status(Response.Status.CREATED).entity(r).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminarRepuesto(@PathParam("id") int id) {
        dao.eliminar(id);
        return Response.ok("{\"mensaje\":\"Repuesto eliminado\"}").build();
    }
}