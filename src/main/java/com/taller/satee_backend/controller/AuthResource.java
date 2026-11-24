/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Endpoint REST de seguridad. Gestiona JWT y permite la sincronización forzada de credenciales en setup.
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.util.EmailUtil;
import com.taller.satee_backend.util.JwtUtil;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private UsuarioDAO dao;

    public static class LoginReq { public String username; public String password; }
    public static class EmailReq { public String correo; }
    public static class PasswordReq { public String username; public String passActual; public String passNueva; }

    public static class TokenResponse {
        public String token;
        public String username;
        public String rol;
        public TokenResponse(String t, String u, String r) { this.token = t; this.username = u; this.rol = r; }
    }

    @POST
    @Path("/login")
    public Response login(LoginReq req) {
        // El DAO se encarga de verificar el BCrypt.checkpw
        Usuario usuario = dao.autenticar(req.username, req.password);
        if (usuario != null) {
            String token = JwtUtil.generarToken(usuario.getUsername(), usuario.getRol());
            return Response.ok(new TokenResponse(token, usuario.getUsername(), usuario.getRol())).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\":\"Credenciales incorrectas\"}").build();
    }

    @GET
    @Path("/setup")
    public Response setup() {
        try {
            Usuario admin = dao.buscarPorUsername("daniel");

            if (admin == null) {
                // CREACIÓN POR PRIMERA VEZ
                admin = new Usuario();
                admin.setNombres("GEOVANNY DANIEL");
                admin.setApellidos("IMBAQUINGO IMBAQUINGO");
                admin.setCedula("1723179071");
                admin.setCorreo("danielimbaquingo1989@gmail.com");
                admin.setUsername("daniel");
                admin.setRol("PROPIETARIO");
                admin.setSucursal("CENTRO");
                admin.setTelefono("0984612833");
                admin.setEstado("ACTIVO");
                admin.setPassword("satee246"); // El DAO aplicará el hash
                dao.guardar(admin);
                return Response.ok("{\"mensaje\":\"¡Administrador creado con éxito!\"}").build();
            } else {
                // ACTUALIZACIÓN FORZADA (Para corregir errores de login)
                admin.setPassword("satee246");
                admin.setEstado("ACTIVO");
                admin.setCedula("1723179071"); // Corrige registros creados con la cédula incompleta
                dao.actualizar(admin);
                return Response.ok("{\"mensaje\":\"¡Credenciales de Daniel actualizadas correctamente!\"}").build();
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error en setup: " + e.getMessage() + "\"}").build();
        }
    }

    @POST
    @Path("/recuperar")
    public Response recuperarPassword(EmailReq req) {
        try {
            Usuario usuario = dao.buscarPorCorreo(req.correo);
            if (usuario != null) {
                String claveTemporal = UUID.randomUUID().toString().substring(0, 8);
                String html = "<h2>Hola, " + usuario.getNombres() + "</h2><p>Tu clave temporal es: <strong>" + claveTemporal + "</strong></p>";
                // Primero se envía el correo: si falla, la contraseña anterior sigue siendo válida
                EmailUtil.enviarCorreo(req.correo, "SATEE - Recuperación", html);
                usuario.setPassword(claveTemporal);
                dao.actualizar(usuario);
            }
            return Response.ok("{\"mensaje\":\"Si el correo existe, recibirás instrucciones\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Fallo al recuperar\"}").build();
        }
    }
}