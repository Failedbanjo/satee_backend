/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 01/03/2026
 * descripción: DAO de Usuarios optimizado con JPAUtil e integrado con Bcrypt.
 * PAQUETES CORREGIDOS PARA satee_backend.
 */
package com.taller.satee_backend.dao; // <-- PAQUETE NUEVO CORREGIDO

import com.taller.satee_backend.model.Usuario; // <-- IMPORTACIÓN CORREGIDA
import com.taller.satee_backend.util.JPAUtil;  // <-- IMPORTACIÓN CORREGIDA
import jakarta.persistence.*;
import org.mindrot.jbcrypt.BCrypt;
import java.util.List;

public class UsuarioDAO {

    public Usuario autenticar(String username, String passwordPlana) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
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
        } finally {
            em.close();
        }
    }

    // --- ESTE ES EL MÉTODO QUE TE DABA ERROR ---
    public List<Usuario> obtenerTodos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u", Usuario.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void guardar(Usuario usuario) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void eliminarUsuario(int id) {
        cambiarEstado(id, "Inactivo");
    }

    // --- ESTE ES EL OTRO MÉTODO QUE TE DABA ERROR ---
    public void cambiarEstado(int id, String nuevoEstado) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario != null) {
                usuario.setEstado(nuevoEstado);
                em.merge(usuario);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Usuario buscarPorUsername(String username) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE u.username = :user", Usuario.class)
                    .setParameter("user", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public Usuario buscarPorCorreo(String correo) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE u.correo = :correo AND u.estado = 'Activo'", Usuario.class)
                    .setParameter("correo", correo)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public void actualizar(Usuario usuario) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(usuario);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}