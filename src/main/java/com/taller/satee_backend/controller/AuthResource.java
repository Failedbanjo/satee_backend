/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: Endpoint REST para el módulo de seguridad. Maneja la autenticación de
 * usuarios (login), la recuperación de claves y la inicialización del sistema (setup).
 */
package com.taller.satee_backend.controller;

import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.util.EmailUtil;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private UsuarioDAO dao = new UsuarioDAO();

    // Clases internas para mapear el JSON de entrada
    public static class LoginReq { public String username; public String password; }
    public static class EmailReq { public String correo; }
    public static class PasswordReq { public String username; public String passActual; public String passNueva; }

    /**
     * Endpoint de inicialización. Crea al administrador principal si no existe.
     * URL: GET http://localhost:8080/satee_backend-1.0-SNAPSHOT/api/auth/setup
     */
    @GET
    @Path("/setup")
    public Response setup() {
        try {
            if (dao.buscarPorUsername("daniel") == null) {
                Usuario admin = new Usuario();

                admin.setNombres("GEOVANNY DANIEL");
                admin.setApellidos("IMBAQUINGO IMBAQUINGO");
                admin.setCedula("1715674931");
                admin.setCorreo("daniel.imbaquingo@satee.com");
                admin.setUsername("daniel");
                admin.setRol("PROPIETARIO");

                admin.setEstado("ACTIVO");
                admin.setSucursal("CENTRO");
                admin.setTelefono("0987654321");

                // Convertimos los números a String poniéndolos entre comillas
                admin.setDiasTrabajo("5");
                admin.setHorasTrabajo("8");

                admin.setPassword(BCrypt.hashpw("satee246", BCrypt.gensalt()));

                dao.guardar(admin);
                return Response.ok("{\"mensaje\":\"¡Administrador creado con éxito!\"}").build();
            }
            return Response.status(Response.Status.CONFLICT).entity("{\"error\":\"El administrador ya existe.\"}").build();
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\":\"Error en el setup: " + e.getMessage() + "\"}").build();
        }
    }

    @POST
    @Path("/login")
    public Response login(LoginReq req) {
        Usuario usuario = dao.autenticar(req.username, req.password);
        if (usuario != null) {
            // Retornamos solo los datos necesarios para el frontend
            return Response.ok("{\"username\":\"" + usuario.getUsername() + "\", \"rol\":\"" + usuario.getRol() + "\"}").build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\":\"Credenciales incorrectas\"}").build();
    }

    @POST
    @Path("/recuperar")
    public Response recuperarPassword(EmailReq req) {
        Usuario usuario = dao.buscarPorCorreo(req.correo);
        if (usuario != null) {
            try {
                String claveTemporal = UUID.randomUUID().toString().substring(0, 8);
                usuario.setPassword(BCrypt.hashpw(claveTemporal, BCrypt.gensalt()));
                dao.actualizar(usuario);

                String html = "<h2>Hola, " + usuario.getNombres() + "</h2><p>Tu nueva clave temporal es: <strong>" + claveTemporal + "</strong></p>";
                EmailUtil.enviarCorreo(req.correo, "SATEE - Recuperación de Contraseña", html);
                return Response.ok("{\"mensaje\":\"Clave temporal enviada al correo\"}").build();
            } catch (Exception e) {
                return Response.serverError().entity("{\"error\":\"Error al enviar correo\"}").build();
            }
        }
        return Response.ok("{\"mensaje\":\"Si el correo existe, recibirás instrucciones\"}").build();
    }

    @PUT
    @Path("/cambiar-password")
    public Response cambiarPassword(PasswordReq req) {
        Usuario usuario = dao.buscarPorUsername(req.username);
        if (usuario != null && BCrypt.checkpw(req.passActual, usuario.getPassword())) {
            usuario.setPassword(BCrypt.hashpw(req.passNueva, BCrypt.gensalt()));
            dao.actualizar(usuario);
            return Response.ok("{\"mensaje\":\"Contraseña actualizada correctamente\"}").build();
        }
        return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"Contraseña actual incorrecta\"}").build();
    }
}