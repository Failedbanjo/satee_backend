/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Endpoints del módulo de cobros: equipos listos, entrega y envío de comprobantes.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dto.MensajeResponse;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.service.FacturacionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/facturacion")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FacturacionResource {

    @Inject
    private FacturacionService facturacionService;

    @GET
    public List<Equipo> listarEquiposListos() {
        return facturacionService.listarPendientesDeCobro();
    }

    @PUT
    @Path("/{id}/entregar")
    public MensajeResponse marcarEntregado(@PathParam("id") int id) {
        facturacionService.entregar(id);
        return new MensajeResponse("Equipo entregado");
    }

    @POST
    @Path("/{id}/enviar-correo")
    public MensajeResponse enviarComprobante(@PathParam("id") int id, @QueryParam("correo") String correo) {
        facturacionService.enviarComprobante(id, correo);
        return new MensajeResponse("Enviado");
    }
}
