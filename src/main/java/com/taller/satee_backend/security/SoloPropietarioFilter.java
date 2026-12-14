/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Rechaza con 403 las peticiones a endpoints @SoloPropietario hechas por otros roles.
 */
package com.taller.satee_backend.security;

import com.taller.satee_backend.dto.ErrorResponse;
import jakarta.annotation.Priority;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
@SoloPropietario
@Priority(Priorities.AUTHORIZATION)
public class SoloPropietarioFilter implements ContainerRequestFilter {

    @Context
    private HttpServletRequest request;

    @Override
    public void filter(ContainerRequestContext contexto) {
        UsuarioSesion sesion = UsuarioSesion.desde(request);
        if (sesion == null || !sesion.esPropietario()) {
            contexto.abortWith(Response.status(Response.Status.FORBIDDEN)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse("Solo el propietario puede realizar esta acción"))
                    .build());
        }
    }
}
