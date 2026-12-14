/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Endpoints de recursos humanos: listado, alta y baja de empleados, y cambio de contraseña propia.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dto.CambioPasswordRequest;
import com.taller.satee_backend.dto.MensajeResponse;
import com.taller.satee_backend.dto.UsuarioResponse;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.security.SoloPropietario;
import com.taller.satee_backend.security.UsuarioSesion;
import com.taller.satee_backend.service.UsuarioService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    private UsuarioService usuarioService;

    @Context
    private HttpServletRequest request;

    @GET
    public List<UsuarioResponse> listarEmpleados() {
        return usuarioService.listar();
    }

    @POST
    @SoloPropietario
    public Response registrarEmpleado(Usuario nuevo) {
        usuarioService.registrar(nuevo);
        return Response.status(Response.Status.CREATED).entity(new MensajeResponse("Empleado registrado")).build();
    }

    @PUT
    @Path("/{id}/despedir")
    @SoloPropietario
    public MensajeResponse despedirEmpleado(@PathParam("id") int id) {
        usuarioService.inhabilitar(id);
        return new MensajeResponse("Estado actualizado");
    }

    /** Cambio de la contraseña propia: el usuario de la ruta debe coincidir con el del token. */
    @PUT
    @Path("/{username}/password")
    public MensajeResponse cambiarPassword(@PathParam("username") String username, CambioPasswordRequest solicitud) {
        CambioPasswordRequest datos = solicitud == null ? new CambioPasswordRequest() : solicitud;
        usuarioService.cambiarPassword(username, datos.passActual, datos.passNueva, UsuarioSesion.desde(request));
        return new MensajeResponse("Contraseña actualizada");
    }
}
