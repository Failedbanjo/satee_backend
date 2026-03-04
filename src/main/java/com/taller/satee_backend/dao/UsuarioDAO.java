/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: DAO de Usuarios blindado con validaciones de integridad y BCrypt.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Usuario;
import com.taller.satee_backend.util.ValidadorCedula;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import org.mindrot.jbcrypt.BCrypt;
import java.util.List;

@RequestScoped
public class UsuarioDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    public Usuario autenticar(String username, String passwordPlana) {
        try {
            Usuario u = em.createQuery("SELECT u FROM Usuario u WHERE u.username = :user AND u.estado = 'ACTIVO'", Usuario.class)
                    .setParameter("user", username)
                    .getSingleResult();

            if (u != null && BCrypt.checkpw(passwordPlana, u.getPassword())) {
                return u;
            }
            return null;
        } catch (NoResultException e) {
            return null;
        }
    }

    @Transactional
    public void guardar(Usuario usuario) {
        // 1. VALIDACIÓN LÓGICA: Cédula Ecuatoriana
        if (!ValidadorCedula.validar(usuario.getCedula())) {
            throw new IllegalArgumentException("La cédula ingresada es inválida.");
        }

        // 2. VALIDACIÓN LÓGICA: Duplicados
        if (buscarPorUsername(usuario.getUsername()) != null) {
            throw new IllegalStateException("El nombre de usuario ya existe.");
        }

        // 3. SEGURIDAD: Encriptación
        String hashed = BCrypt.hashpw(usuario.getPassword(), BCrypt.gensalt());
        usuario.setPassword(hashed);
        em.persist(usuario);
    }

    @Transactional
    public void actualizar(Usuario usuario) {
        Usuario existente = em.find(Usuario.class, usuario.getId());

        if (existente != null) {
            // Si el usuario intenta cambiar la cédula, la re-validamos
            if (!usuario.getCedula().equals(existente.getCedula()) && !ValidadorCedula.validar(usuario.getCedula())) {
                throw new IllegalArgumentException("La nueva cédula es inválida.");
            }

            // Gestión de contraseña (solo encriptar si cambió)
            if (!usuario.getPassword().equals(existente.getPassword())) {
                String hashed = BCrypt.hashpw(usuario.getPassword(), BCrypt.gensalt());
                usuario.setPassword(hashed);
            }
            em.merge(usuario);
        }
    }

    @Transactional
    public void eliminarUsuario(int id) {
        cambiarEstado(id, "INACTIVO");
    }

    @Transactional
    public void cambiarEstado(int id, String nuevoEstado) {
        Usuario usuario = em.find(Usuario.class, id);
        if (usuario != null) {
            usuario.setEstado(nuevoEstado);
            em.merge(usuario);
        }
    }

    public List<Usuario> obtenerTodos() {
        return em.createQuery("SELECT u FROM Usuario u", Usuario.class).getResultList();
    }

    public Usuario buscarPorUsername(String username) {
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE u.username = :user", Usuario.class)
                    .setParameter("user", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public Usuario buscarPorCorreo(String correo) {
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE u.correo = :correo AND u.estado = 'ACTIVO'", Usuario.class)
                    .setParameter("correo", correo)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}