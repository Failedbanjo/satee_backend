/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Endpoints públicos de autenticación: login, recuperación de contraseña y configuración inicial.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dto.CorreoRequest;
import com.taller.satee_backend.dto.LoginRequest;
import com.taller.satee_backend.dto.MensajeResponse;
import com.taller.satee_backend.dto.TokenResponse;
import com.taller.satee_backend.service.AuthService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private AuthService authService;

    @POST
    @Path("/login")
    public TokenResponse login(LoginRequest solicitud) {
        return solicitud == null
                ? authService.iniciarSesion(null, null)
                : authService.iniciarSesion(solicitud.username, solicitud.password);
    }

    @GET
    @Path("/setup")
    public MensajeResponse setup() {
        return new MensajeResponse(authService.configurarAdministrador());
    }

    @POST
    @Path("/recuperar")
    public MensajeResponse recuperarPassword(CorreoRequest solicitud) {
        authService.recuperarPassword(solicitud == null ? null : solicitud.correo);
        return new MensajeResponse("Si el correo existe, recibirás instrucciones");
    }
}
