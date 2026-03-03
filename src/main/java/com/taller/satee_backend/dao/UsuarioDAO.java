/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: DAO de Usuarios optimizado e integrado con Bcrypt.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.model.Usuario;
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
            Usuario u = em.createQuery("SELECT u FROM Usuario u WHERE u.username = :user AND u.estado = 'Activo'", Usuario.class)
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

    public List<Usuario> obtenerTodos() {
        return em.createQuery("SELECT u FROM Usuario u", Usuario.class).getResultList();
    }

    @Transactional
    public void guardar(Usuario usuario) {
        em.persist(usuario);
    }

    @Transactional
    public void eliminarUsuario(int id) {
        cambiarEstado(id, "Inactivo");
    }

    @Transactional
    public void cambiarEstado(int id, String nuevoEstado) {
        Usuario usuario = em.find(Usuario.class, id);
        if (usuario != null) {
            usuario.setEstado(nuevoEstado);
            em.merge(usuario);
        }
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
            return em.createQuery("SELECT u FROM Usuario u WHERE u.correo = :correo AND u.estado = 'Activo'", Usuario.class)
                    .setParameter("correo", correo)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Transactional
    public void actualizar(Usuario usuario) {
        em.merge(usuario);
    }
}