/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Endpoints de bodega. Consultar es libre para el personal; modificar es solo del propietario.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dto.MensajeResponse;
import com.taller.satee_backend.model.Repuesto;
import com.taller.satee_backend.security.SoloPropietario;
import com.taller.satee_backend.service.InventarioService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/inventario")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventarioResource {

    @Inject
    private InventarioService inventarioService;

    @GET
    public List<Repuesto> obtenerInventario() {
        return inventarioService.listar();
    }

    @POST
    @SoloPropietario
    public Response agregarRepuesto(Repuesto repuesto) {
        Repuesto creado = inventarioService.registrar(repuesto);
        return Response.status(Response.Status.CREATED).entity(creado).build();
    }

    @DELETE
    @Path("/{id}")
    @SoloPropietario
    public MensajeResponse eliminarRepuesto(@PathParam("id") int id) {
        inventarioService.eliminar(id);
        return new MensajeResponse("Componente eliminado");
    }

    @PUT
    @Path("/{id}/stock")
    @SoloPropietario
    public MensajeResponse reponerStock(@PathParam("id") int id, @QueryParam("cantidad") int cantidad) {
        inventarioService.reponerStock(id, cantidad);
        return new MensajeResponse("Stock actualizado");
    }
}
