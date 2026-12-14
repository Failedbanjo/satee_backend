/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Acceso a datos de usuarios (empleados). El cifrado y las validaciones viven en los servicios.
 */
package com.taller.satee_backend.dao;

import com.taller.satee_backend.constantes.EstadosUsuario;
import com.taller.satee_backend.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UsuarioDAO {

    @PersistenceContext(unitName = "TallerPU")
    private EntityManager em;

    @Transactional(Transactional.TxType.MANDATORY)
    public void guardar(Usuario usuario) {
        em.persist(usuario);
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public Usuario actualizar(Usuario usuario) {
        return em.merge(usuario);
    }

    public Optional<Usuario> buscarPorId(int id) {
        return Optional.ofNullable(em.find(Usuario.class, id));
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        return em.createQuery("SELECT u FROM Usuario u WHERE u.username = :username", Usuario.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    public Optional<Usuario> buscarActivoPorUsername(String username) {
        return em.createQuery("SELECT u FROM Usuario u WHERE u.username = :username AND u.estado = :estado",
                        Usuario.class)
                .setParameter("username", username)
                .setParameter("estado", EstadosUsuario.ACTIVO)
                .getResultStream()
                .findFirst();
    }

    public Optional<Usuario> buscarActivoPorCorreo(String correo) {
        return em.createQuery("SELECT u FROM Usuario u WHERE u.correo = :correo AND u.estado = :estado",
                        Usuario.class)
                .setParameter("correo", correo)
                .setParameter("estado", EstadosUsuario.ACTIVO)
                .getResultStream()
                .findFirst();
    }

    public List<Usuario> obtenerTodos() {
        return em.createQuery("SELECT u FROM Usuario u ORDER BY u.id", Usuario.class).getResultList();
    }
}
