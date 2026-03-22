/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Controlador de equipos con cobro dinámico, inventario y Fast-Track para instalaciones.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.dao.RepuestoDAO;
import com.taller.satee_backend.dao.HistorialRepuestoDAO;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.model.Repuesto;
import com.taller.satee_backend.model.HistorialRepuesto;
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

    @Inject
    private RepuestoDAO repuestoDAO;

    @Inject
    private HistorialRepuestoDAO historialDAO;

    public static class DiagnosticoReq {
        public Equipo equipo;
        public Integer idRepuesto;
        public Integer cantidad;
    }

    @POST
    public Response registrarEquipo(Equipo nuevoEquipo) {
        try {
            nuevoEquipo.setEstado("INGRESADO");
            dao.guardar(nuevoEquipo);
            return Response.status(Response.Status.CREATED).entity("{\"mensaje\":\"Equipo registrado\"}").build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Fallo interno\"}").build();
        }
    }

    // NUEVO: Endpoint Fast-Track para instalaciones (Se salta el taller y va a facturación)
    @POST
    @Path("/instalacion")
    public Response registrarInstalacion(DiagnosticoReq req) {
        try {
            Equipo e = req.equipo;
            e.setEstado("REPARADO"); // Estado clave para que aparezca en facturación
            dao.guardar(e);

            if (req.idRepuesto != null && req.cantidad != null && req.cantidad > 0) {
                Repuesto repuesto = repuestoDAO.buscarPorId(req.idRepuesto);
                if (repuesto != null) {
                    double totalRepuestos = repuesto.getPrecioPublico() * req.cantidad;
                    e.setCostoAproximado(e.getCostoAproximado() + totalRepuestos);
                    repuestoDAO.restarStock(req.idRepuesto, req.cantidad);

                    HistorialRepuesto historial = new HistorialRepuesto();
                    historial.setEquipoId(e.getId());
                    historial.setNombreRepuesto(repuesto.getNombreRepuesto());
                    historial.setCantidad(req.cantidad);
                    historial.setPrecioUnitario(repuesto.getPrecioPublico());
                    historial.setSubtotal(totalRepuestos);
                    historialDAO.guardar(historial);
                }
            }
            dao.actualizar(e);
            return Response.status(Response.Status.CREATED).entity("{\"mensaje\":\"Instalación registrada\"}").build();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + ex.getMessage() + "\"}").build();
        } catch (Exception ex) {
            return Response.serverError().entity("{\"error\":\"Fallo interno al registrar instalación\"}").build();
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

    @GET
    @Path("/{id}/repuestos")
    public Response obtenerRepuestosUsados(@PathParam("id") int equipoId) {
        return Response.ok(historialDAO.buscarPorEquipo(equipoId)).build();
    }

    @PUT
    @Path("/{id}/diagnostico")
    public Response actualizarDiagnostico(@PathParam("id") int id, DiagnosticoReq req) {
        try {
            Equipo e = req.equipo;
            e.setId(id);

            if (req.idRepuesto != null && req.cantidad != null && req.cantidad > 0) {
                Repuesto repuesto = repuestoDAO.buscarPorId(req.idRepuesto);
                if (repuesto != null) {
                    double totalRepuestos = repuesto.getPrecioPublico() * req.cantidad;
                    e.setCostoAproximado(e.getCostoAproximado() + totalRepuestos);
                    repuestoDAO.restarStock(req.idRepuesto, req.cantidad);

                    HistorialRepuesto historial = new HistorialRepuesto();
                    historial.setEquipoId(e.getId());
                    historial.setNombreRepuesto(repuesto.getNombreRepuesto());
                    historial.setCantidad(req.cantidad);
                    historial.setPrecioUnitario(repuesto.getPrecioPublico());
                    historial.setSubtotal(totalRepuestos);
                    historialDAO.guardar(historial);
                }
            }

            dao.actualizar(e);
            return Response.ok("{\"mensaje\":\"Expediente actualizado\"}").build();
        } catch (IllegalStateException ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + ex.getMessage() + "\"}").build();
        } catch (Exception ex) {
            return Response.serverError().entity("{\"error\":\"Fallo al procesar diagnóstico.\"}").build();
        }
    }
}