/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Reglas de gestión de empleados: alta, baja y cambio de contraseña.
 */
package com.taller.satee_backend.service;

import com.taller.satee_backend.constantes.EstadosUsuario;
import com.taller.satee_backend.constantes.Roles;
import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.dto.UsuarioResponse;
import com.taller.satee_backend.exception.AccesoDenegadoException;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.security.PasswordUtil;
import com.taller.satee_backend.security.UsuarioSesion;
import com.taller.satee_backend.util.ValidadorCedula;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class UsuarioService {

    static final int LONGITUD_MINIMA_PASSWORD = 6;

    private final UsuarioDAO usuarioDAO;

    @Inject
    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /** Requerido por CDI para crear el proxy del bean. */
    protected UsuarioService() {
        this(null);
    }

    public List<UsuarioResponse> listar() {
        return usuarioDAO.obtenerTodos().stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional
    public void registrar(Usuario nuevo) {
        if (nuevo == null) {
            throw new NegocioException("Faltan los datos del empleado");
        }
        if (!ValidadorCedula.validar(nuevo.getCedula())) {
            throw new NegocioException("La cédula ingresada es inválida.");
        }
        validarPassword(nuevo.getPassword());
        if (nuevo.getUsername() != null && usuarioDAO.buscarPorUsername(nuevo.getUsername()).isPresent()) {
            throw new NegocioException("El nombre de usuario ya existe.");
        }

        nuevo.setId(0);
        // El único propietario es el dueño del taller: todo empleado nuevo es técnico,
        // aunque la petición intente enviar otro rol
        nuevo.setRol(Roles.TECNICO);
        nuevo.setEstado(EstadosUsuario.ACTIVO);
        nuevo.setPassword(PasswordUtil.cifrar(nuevo.getPassword()));
        usuarioDAO.guardar(nuevo);
    }

    /** Inhabilita el acceso de un técnico. Las cuentas de propietario no se pueden inhabilitar. */
    @Transactional
    public void inhabilitar(int id) {
        Usuario usuario = usuarioDAO.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("El empleado no existe"));
        if (Roles.PROPIETARIO.equals(usuario.getRol())) {
            throw new NegocioException("No se puede inhabilitar a un propietario");
        }
        usuario.setEstado(EstadosUsuario.INACTIVO);
        usuarioDAO.actualizar(usuario);
    }

    /** Cambia la contraseña del propio usuario, comprobando la contraseña actual. */
    @Transactional
    public void cambiarPassword(String username, String passActual, String passNueva, UsuarioSesion sesion) {
        if (sesion == null || !sesion.getUsername().equals(username)) {
            throw new AccesoDenegadoException("Solo puede cambiar su propia contraseña");
        }
        validarPassword(passNueva);

        Usuario usuario = usuarioDAO.buscarActivoPorUsername(username)
                .filter(u -> PasswordUtil.coincide(passActual, u.getPassword()))
                .orElseThrow(() -> new NegocioException("La contraseña actual es incorrecta"));

        usuario.setPassword(PasswordUtil.cifrar(passNueva));
        usuarioDAO.actualizar(usuario);
    }

    private static void validarPassword(String password) {
        if (password == null || password.trim().length() < LONGITUD_MINIMA_PASSWORD) {
            throw new NegocioException("La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres");
        }
    }
}
