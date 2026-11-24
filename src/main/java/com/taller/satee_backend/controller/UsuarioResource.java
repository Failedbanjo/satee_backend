/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Gestión de empleados con validaciones de negocio.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.model.Usuario;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    private UsuarioDAO dao;

    public static class CambioPasswordReq { public String passActual; public String passNueva; }

    @GET
    public Response listarEmpleados() {
        List<Usuario> lista = dao.obtenerTodos();
        // Las entidades llegan desacopladas: nunca se envía el hash de la contraseña al cliente
        lista.forEach(u -> u.setPassword(null));
        return Response.ok(lista).build();
    }

    // NUEVO: Cambio de contraseña del usuario en sesión (validado contra el token JWT)
    @PUT
    @Path("/{username}/password")
    public Response cambiarPassword(@PathParam("username") String username, CambioPasswordReq req,
                                    @Context HttpServletRequest request) {
        String usuarioToken = (String) request.getAttribute("username");
        if (usuarioToken == null || !usuarioToken.equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).entity("{\"error\":\"Solo puede cambiar su propia contraseña\"}").build();
        }
        if (req == null || req.passNueva == null || req.passNueva.trim().length() < 6) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"La nueva contraseña debe tener al menos 6 caracteres\"}").build();
        }
        Usuario usuario = dao.autenticar(username, req.passActual);
        if (usuario == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"La contraseña actual es incorrecta\"}").build();
        }
        usuario.setPassword(req.passNueva);
        dao.actualizar(usuario);
        return Response.ok("{\"mensaje\":\"Contraseña actualizada\"}").build();
    }

    @POST
    public Response registrarEmpleado(Usuario nuevo) {
        try {
            nuevo.setEstado("ACTIVO");
            dao.guardar(nuevo);
            return Response.status(Response.Status.CREATED).entity("{\"mensaje\":\"Empleado registrado\"}").build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            return Response.serverError().build();
        }
    }

    @PUT
    @Path("/{id}/despedir")
    public Response despedirEmpleado(@PathParam("id") int id) {
        dao.cambiarEstado(id, "INACTIVO");
        return Response.ok("{\"mensaje\":\"Estado actualizado\"}").build();
    }
}