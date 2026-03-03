/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: Controlador REST completo para la gestión de equipos.
 * Incluye búsqueda por cédula, y soporte para vista Personal y Global.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.model.Equipo;
import jakarta.inject.Inject; // <-- IMPORTACIÓN PARA CDI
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
            nuevoEquipo.setDescripcionReparacion("Pendiente de diagnóstico en taller.");
            nuevoEquipo.setCostoAproximado(0.0);
            nuevoEquipo.setEstado("Pendiente");

            dao.guardar(nuevoEquipo);
            return Response.status(Response.Status.CREATED)
                    .entity("{\"mensaje\":\"Equipo registrado exitosamente\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error al registrar equipo\"}").build();
        }
    }

    @GET
    public Response listarEquipos(
            @QueryParam("modo") String modo,
            @QueryParam("tecnico") String tecnico,
            @QueryParam("rol") String rol,
            @QueryParam("q") String q) {
        try {
            List<Equipo> lista;

            // Lógica de búsqueda
            if (q != null && !q.trim().isEmpty()) {
                if ("PROPIETARIO".equals(rol) && "personal".equals(modo)) {
                    lista = dao.buscarEquipos(q, "SOPORTE", tecnico);
                } else if ("PROPIETARIO".equals(rol)) {
                    lista = dao.buscarEquipos(q, "PROPIETARIO", tecnico);
                } else {
                    lista = dao.buscarEquipos(q, "SOPORTE", tecnico);
                }
            } else {
                if ("PROPIETARIO".equals(rol)) {
                    if ("personal".equals(modo)) {
                        lista = dao.obtenerPorTecnico(tecnico);
                    } else {
                        lista = dao.obtenerTodos();
                    }
                } else {
                    lista = dao.obtenerPorTecnico(tecnico);
                }
            }
            return Response.ok(lista).build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error al listar reparaciones\"}").build();
        }
    }

    @PUT
    @Path("/{id}/diagnostico")
    public Response actualizarDiagnostico(@PathParam("id") int id, Equipo datosActualizados) {
        try {
            Equipo equipo = dao.buscarPorId(id);
            if (equipo != null) {
                equipo.setDescripcionReparacion(datosActualizados.getDescripcionReparacion());
                equipo.setCostoAproximado(datosActualizados.getCostoAproximado());
                equipo.setEstado(datosActualizados.getEstado());

                dao.actualizar(equipo);
                return Response.ok("{\"mensaje\":\"Diagnóstico guardado correctamente\"}").build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Equipo no encontrado\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error al procesar diagnóstico\"}").build();
        }
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") int id) {
        try {
            Equipo equipo = dao.buscarPorId(id);
            if (equipo != null) {
                return Response.ok(equipo).build();
            }
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (Exception e) {
            return Response.serverError().build();
        }
    }
}