/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Reglas de autenticación: inicio de sesión, recuperación de contraseña y alta del administrador inicial.
 */
package com.taller.satee_backend.service;

import com.taller.satee_backend.constantes.EstadosUsuario;
import com.taller.satee_backend.constantes.Roles;
import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.dto.TokenResponse;
import com.taller.satee_backend.exception.ApiException;
import com.taller.satee_backend.exception.CredencialesInvalidasException;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.security.JwtUtil;
import com.taller.satee_backend.security.PasswordUtil;
import com.taller.satee_backend.util.EmailUtil;
import com.taller.satee_backend.util.HtmlUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.security.SecureRandom;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class AuthService {

    private static final Logger LOG = Logger.getLogger(AuthService.class.getName());

    private static final String ADMIN_USERNAME = "daniel";
    private static final String ADMIN_PASSWORD = "satee246";
    private static final String ADMIN_CEDULA = "1723179071";
    private static final String CORREO_POR_DEFECTO = "sin-correo@satee.com";

    private static final String CARACTERES_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LONGITUD_CLAVE_TEMPORAL = 8;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioDAO usuarioDAO;

    @Inject
    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /** Requerido por CDI para crear el proxy del bean. */
    protected AuthService() {
        this(null);
    }

    public TokenResponse iniciarSesion(String username, String password) {
        if (esVacio(username) || esVacio(password)) {
            throw new CredencialesInvalidasException();
        }
        Usuario usuario = usuarioDAO.buscarActivoPorUsername(username.trim())
                .filter(u -> PasswordUtil.coincide(password, u.getPassword()))
                .orElseThrow(CredencialesInvalidasException::new);

        String token = JwtUtil.generarToken(usuario.getUsername(), usuario.getRol());
        return new TokenResponse(token, usuario.getUsername(), usuario.getRol());
    }

    /**
     * Crea el administrador inicial o, si ya existe, restablece su contraseña y lo reactiva.
     *
     * @return mensaje que describe la acción realizada
     */
    @Transactional
    public String configurarAdministrador() {
        Optional<Usuario> existente = usuarioDAO.buscarPorUsername(ADMIN_USERNAME);
        if (existente.isPresent()) {
            Usuario admin = existente.get();
            admin.setPassword(PasswordUtil.cifrar(ADMIN_PASSWORD));
            admin.setEstado(EstadosUsuario.ACTIVO);
            admin.setCedula(ADMIN_CEDULA);
            usuarioDAO.actualizar(admin);
            return "¡Credenciales de Daniel actualizadas correctamente!";
        }

        usuarioDAO.guardar(crearAdministrador());
        return "¡Administrador creado con éxito!";
    }

    /**
     * Envía una clave temporal al correo indicado. La contraseña solo cambia si el correo se envió,
     * para que el usuario no pierda el acceso si el envío falla. Si el correo no existe no se revela.
     */
    @Transactional
    public void recuperarPassword(String correo) {
        if (esVacio(correo)) {
            throw new NegocioException("El correo es obligatorio");
        }
        String correoLimpio = correo.trim();
        if (CORREO_POR_DEFECTO.equalsIgnoreCase(correoLimpio)) {
            return;
        }

        Optional<Usuario> encontrado = usuarioDAO.buscarActivoPorCorreo(correoLimpio);
        if (encontrado.isEmpty()) {
            return;
        }

        Usuario usuario = encontrado.get();
        String claveTemporal = generarClaveTemporal();
        String html = "<h2>Hola, " + HtmlUtil.escapar(usuario.getNombres()) + "</h2>"
                + "<p>Tu clave temporal es: <strong>" + claveTemporal + "</strong></p>"
                + "<p>Cámbiala desde la opción Seguridad de Cuenta al ingresar.</p>";
        try {
            EmailUtil.enviarCorreo(correoLimpio, "SATEE - Recuperación", html);
        } catch (MessagingException e) {
            LOG.log(Level.WARNING, "No se pudo enviar el correo de recuperación", e);
            throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, "Fallo al recuperar");
        }

        usuario.setPassword(PasswordUtil.cifrar(claveTemporal));
        usuarioDAO.actualizar(usuario);
    }

    private static Usuario crearAdministrador() {
        Usuario admin = new Usuario();
        admin.setNombres("GEOVANNY DANIEL");
        admin.setApellidos("IMBAQUINGO IMBAQUINGO");
        admin.setCedula(ADMIN_CEDULA);
        admin.setCorreo("danielimbaquingo1989@gmail.com");
        admin.setUsername(ADMIN_USERNAME);
        admin.setRol(Roles.PROPIETARIO);
        admin.setSucursal("CENTRO");
        admin.setTelefono("0984612833");
        admin.setEstado(EstadosUsuario.ACTIVO);
        admin.setPassword(PasswordUtil.cifrar(ADMIN_PASSWORD));
        return admin;
    }

    static String generarClaveTemporal() {
        StringBuilder clave = new StringBuilder(LONGITUD_CLAVE_TEMPORAL);
        for (int i = 0; i < LONGITUD_CLAVE_TEMPORAL; i++) {
            clave.append(CARACTERES_CLAVE.charAt(ALEATORIO.nextInt(CARACTERES_CLAVE.length())));
        }
        return clave.toString();
    }

    private static boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
