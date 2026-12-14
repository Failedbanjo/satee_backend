/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Endpoints de órdenes de trabajo: ingreso, instalaciones, diagnóstico y consultas.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dto.DiagnosticoRequest;
import com.taller.satee_backend.dto.MensajeResponse;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.model.HistorialRepuesto;
import com.taller.satee_backend.security.UsuarioSesion;
import com.taller.satee_backend.service.EquipoService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/equipos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EquipoResource {

    @Inject
    private EquipoService equipoService;

    @Context
    private HttpServletRequest request;

    @POST
    public Response registrarEquipo(Equipo equipo) {
        equipoService.registrar(equipo);
        return creado("Equipo registrado");
    }

    /** Instalaciones: se saltan el taller y pasan directo a facturación. */
    @POST
    @Path("/instalacion")
    public Response registrarInstalacion(DiagnosticoRequest solicitud) {
        equipoService.registrarInstalacion(solicitud);
        return creado("Instalación registrada");
    }

    /** Los parámetros "rol" y "tecnico" se aceptan por compatibilidad, pero se toman del token. */
    @GET
    public List<Equipo> listarEquipos(@QueryParam("modo") String modo, @QueryParam("q") String busqueda) {
        return equipoService.listar(modo, busqueda, UsuarioSesion.desde(request));
    }

    @GET
    @Path("/{id}/repuestos")
    public List<HistorialRepuesto> obtenerRepuestosUsados(@PathParam("id") int equipoId) {
        return equipoService.obtenerRepuestosUsados(equipoId);
    }

    @PUT
    @Path("/{id}/diagnostico")
    public MensajeResponse actualizarDiagnostico(@PathParam("id") int id, DiagnosticoRequest solicitud) {
        equipoService.actualizarDiagnostico(id, solicitud);
        return new MensajeResponse("Expediente actualizado");
    }

    private static Response creado(String mensaje) {
        return Response.status(Response.Status.CREATED).entity(new MensajeResponse(mensaje)).build();
    }
}
