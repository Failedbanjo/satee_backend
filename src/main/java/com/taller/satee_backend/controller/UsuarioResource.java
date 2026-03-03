/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: Endpoint REST para la gestión de empleados/usuarios y seguridad.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.util.EmailUtil;
import com.taller.satee_backend.util.ValidadorCedula;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    private UsuarioDAO dao;

    @GET
    public Response listarEmpleados() {
        try {
            System.out.println("Arrancando listarEmpleados...");
            List<Usuario> lista = dao.obtenerTodos();
            System.out.println("Exito! Usuarios encontrados: " + lista.size());

            return Response.ok(lista).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("{\"error\":\"Error interno: " + e.getMessage() + "\"}").build();
        }
    }

    @POST
    public Response registrarEmpleado(Usuario nuevoEmpleado) {
        try {
            if (!ValidadorCedula.validar(nuevoEmpleado.getCedula())) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"La cédula ingresada no es válida.\"}").build();
            }

            if (dao.buscarPorUsername(nuevoEmpleado.getUsername()) != null) {
                return Response.status(Response.Status.CONFLICT)
                        .entity("{\"error\":\"El nombre de usuario ya está registrado.\"}").build();
            }

            nuevoEmpleado.setEstado("Activo");
            nuevoEmpleado.setPassword(BCrypt.hashpw(nuevoEmpleado.getPassword(), BCrypt.gensalt()));

            dao.guardar(nuevoEmpleado);
            return Response.status(Response.Status.CREATED)
                    .entity("{\"mensaje\":\"Empleado registrado con éxito\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error interno al guardar\"}").build();
        }
    }

    @PUT
    @Path("/{id}/despedir")
    public Response despedirEmpleado(@PathParam("id") int id) {
        try {
            dao.cambiarEstado(id, "Inactivo");
            return Response.ok("{\"mensaje\":\"Empleado desactivado correctamente\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error al desactivar empleado\"}").build();
        }
    }

    // --- MÉTODO PARA CAMBIAR CONTRASEÑA (Desde el panel de seguridad) ---
    public static class CambioClaveRequest {
        public String passActual;
        public String passNueva;
    }

    @PUT
    @Path("/{username}/password")
    public Response cambiarPassword(@PathParam("username") String username, CambioClaveRequest peticion) {
        try {
            Usuario usuario = dao.buscarPorUsername(username);

            // Validamos existencia y hash correcto
            if (usuario != null && BCrypt.checkpw(peticion.passActual, usuario.getPassword())) {

                // Encriptamos la nueva y guardamos
                String nuevaPasswordEncriptada = BCrypt.hashpw(peticion.passNueva, BCrypt.gensalt());
                usuario.setPassword(nuevaPasswordEncriptada);
                dao.actualizar(usuario);

                return Response.ok("{\"mensaje\":\"Contraseña actualizada correctamente\"}").build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\":\"La contraseña actual es incorrecta\"}").build();
            }
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error de servidor\"}").build();
        }
    }

    // RECUPERACIÓN DE CONTRASEÑA
    public static class CorreoRequest {
        public String correo;
    }

    @POST
    @Path("/recuperar-password")
    public Response recuperarPassword(CorreoRequest req) {
        try {
            Usuario usuario = dao.buscarPorCorreo(req.correo);

            if (usuario != null) {
                // 1. Generar clave temporal
                String claveTemporal = java.util.UUID.randomUUID().toString().substring(0, 8);

                // 2. Encriptar y guardar
                usuario.setPassword(BCrypt.hashpw(claveTemporal, BCrypt.gensalt()));
                dao.actualizar(usuario);

                // 3. Enviar correo
                String asunto = "SATEE - Recuperacion de Contrasena";
                String mensaje = "<div style='font-family: Arial; padding: 20px; border: 1px solid #ddd;'>"
                        + "<h2 style='color: #0369a1;'>Hola, " + usuario.getNombres() + "</h2>"
                        + "<p>Se ha solicitado un restablecimiento de contrasena para tu cuenta (<strong>" + usuario.getUsername() + "</strong>).</p>"
                        + "<p>Tu nueva clave temporal es: <strong style='font-size: 18px; color: #dc2626;'>" + claveTemporal + "</strong></p>"
                        + "<p><em>Inicia sesion con esta clave y cambiala inmediatamente en el apartado de Seguridad.</em></p>"
                        + "</div>";

                EmailUtil.enviarCorreo(req.correo, asunto, mensaje);
            }

            return Response.ok("{\"mensaje\":\"Si el correo existe en nuestro sistema, recibirás instrucciones en breve.\"}").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().entity("{\"error\":\"Error interno al procesar la solicitud.\"}").build();
        }
    }
}