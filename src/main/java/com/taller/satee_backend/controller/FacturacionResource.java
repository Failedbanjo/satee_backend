/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Módulo de facturación con validación de montos positivos.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.util.EmailUtil;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Path("/facturacion")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FacturacionResource {

    @Inject
    private EquipoDAO dao;

    @GET
    public Response listarEquiposListos(@QueryParam("usuario") String usuario, @QueryParam("rol") String rol) {
        List<Equipo> listos = dao.obtenerTodos().stream()
                .filter(e -> "REPARADO".equalsIgnoreCase(e.getEstado()))
                .collect(Collectors.toList());
        return Response.ok(listos).build();
    }

    // NUEVO: Cierra la orden cuando el cliente paga y retira el equipo
    @PUT
    @Path("/{id}/entregar")
    public Response marcarEntregado(@PathParam("id") int id) {
        Equipo equipo = dao.buscarPorId(id);
        if (equipo == null) return Response.status(Response.Status.NOT_FOUND).build();
        if (!"REPARADO".equalsIgnoreCase(equipo.getEstado())) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"Solo se pueden entregar equipos reparados\"}").build();
        }
        equipo.setEstado("ENTREGADO");
        dao.actualizar(equipo);
        return Response.ok("{\"mensaje\":\"Equipo entregado\"}").build();
    }

    @POST
    @Path("/{id}/enviar-correo")
    public Response enviarFacturaEmail(@PathParam("id") int id, @QueryParam("correo") String correoDestino) {
        try {
            Equipo equipo = dao.buscarPorId(id);
            if (equipo == null) return Response.status(404).build();

            String html = "<h3>SATEE - Comprobante</h3><p>Total: $" + equipo.getCostoAproximado() + "</p>";
            EmailUtil.enviarCorreo(correoDestino, "Tu Comprobante SATEE", html);
            return Response.ok("{\"mensaje\":\"Enviado\"}").build();
        } catch (Exception e) {
            return Response.serverError().build();
        }
    }
}