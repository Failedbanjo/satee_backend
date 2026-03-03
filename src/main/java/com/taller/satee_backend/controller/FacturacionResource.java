/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: Módulo de facturación.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.util.EmailUtil;
import jakarta.inject.Inject; // <-- IMPORTACIÓN PARA CDI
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
    public Response listarEquiposListos(
            @QueryParam("usuario") String usuario,
            @QueryParam("rol") String rol,
            @QueryParam("q") String q) {
        try {
            System.out.println("Arrancando Facturacion: listarEquiposListos...");
            List<Equipo> todosLosEquipos;

            if (q != null && !q.trim().isEmpty()) {
                if ("PROPIETARIO".equals(rol)) {
                    todosLosEquipos = dao.buscarEquipos(q, "PROPIETARIO", usuario);
                } else {
                    todosLosEquipos = dao.buscarEquipos(q, "SOPORTE", usuario);
                }
            } else {
                todosLosEquipos = dao.obtenerPorTecnico(usuario);
            }

            List<Equipo> listos = todosLosEquipos.stream()
                    .filter(e -> "Listo".equalsIgnoreCase(e.getEstado()))
                    .collect(Collectors.toList());

            System.out.println("¡Éxito! Equipos listos para facturar: " + listos.size());
            return Response.ok(listos).build();

        } catch (Exception e) {
            System.out.println("¡BINGO! Atrapamos el error en Facturación:");
            e.printStackTrace(); // <-- Esto imprimirá el error real en Render
            return Response.serverError().entity("{\"error\":\"Error al cargar los cobros: " + e.getMessage() + "\"}").build();
        }
    }

    @POST
    @Path("/{id}/enviar-correo")
    public Response enviarFacturaEmail(@PathParam("id") int id, @QueryParam("correo") String correoDestino) {
        try {
            Equipo equipo = dao.buscarPorId(id);
            if (equipo == null) {
                return Response.status(Response.Status.NOT_FOUND).entity("{\"error\":\"Equipo no encontrado\"}").build();
            }

            double subtotal = equipo.getCostoAproximado();
            double iva = subtotal * 0.15;
            double total = subtotal + iva;

            String asunto = "SATEE - Tu Comprobante de Servicio Tecnico #" + equipo.getId();
            String html = "<div style='font-family: Arial, sans-serif; max-width: 500px; margin: 0 auto; border: 1px solid #e2e8f0; padding: 20px; border-radius: 8px;'>"
                    + "<h2 style='color: #0ea5e9; text-align: center;'>SATEE SOPORTE</h2>"
                    + "<p>Hola <strong>" + equipo.getNombresCliente() + " " + equipo.getApellidosCliente() + "</strong>, gracias por confiar en nosotros.</p>"
                    + "<hr style='border: 0; border-top: 1px dashed #cbd5e1;'>"
                    + "<p><strong>Equipo:</strong> " + equipo.getTipoEquipo() + " " + equipo.getMarca() + "<br>"
                    + "<strong>Trabajo Realizado:</strong> " + equipo.getDescripcionReparacion() + "</p>"
                    + "<hr style='border: 0; border-top: 1px dashed #cbd5e1;'>"
                    + "<p><strong>Subtotal:</strong> $" + String.format("%.2f", subtotal) + "<br>"
                    + "<strong>IVA (15%):</strong> $" + String.format("%.2f", iva) + "</p>"
                    + "<h3 style='color: #10b981;'>TOTAL ABONADO: $" + String.format("%.2f", total) + "</h3>"
                    + "<p style='font-size: 12px; color: #64748b; text-align: center;'>Comprobante electronico generado automaticamente.</p>"
                    + "</div>";

            EmailUtil.enviarCorreo(correoDestino, asunto, html);
            return Response.ok("{\"mensaje\":\"Factura enviada con éxito\"}").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("{\"error\":\"Error al enviar el correo. Revisa las credenciales de Gmail.\"}").build();
        }
    }
}