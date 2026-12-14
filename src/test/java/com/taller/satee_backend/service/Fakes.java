package com.taller.satee_backend.service;

import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.dao.HistorialRepuestoDAO;
import com.taller.satee_backend.dao.RepuestoDAO;
import com.taller.satee_backend.dao.UsuarioDAO;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.model.HistorialRepuesto;
import com.taller.satee_backend.model.Repuesto;
import com.taller.satee_backend.model.Usuario;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** DAOs en memoria para probar los servicios sin base de datos. */
final class Fakes {

    private Fakes() {
    }

    static class UsuarioDAOEnMemoria extends UsuarioDAO {
        final Map<Integer, Usuario> datos = new LinkedHashMap<>();

        @Override
        public void guardar(Usuario u) {
            u.setId(datos.size() + 1);
            datos.put(u.getId(), u);
        }

        @Override
        public Usuario actualizar(Usuario u) {
            datos.put(u.getId(), u);
            return u;
        }

        @Override
        public Optional<Usuario> buscarPorId(int id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public Optional<Usuario> buscarPorUsername(String username) {
            return datos.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
        }

        @Override
        public Optional<Usuario> buscarActivoPorUsername(String username) {
            return buscarPorUsername(username).filter(u -> "ACTIVO".equals(u.getEstado()));
        }

        @Override
        public List<Usuario> obtenerTodos() {
            return new ArrayList<>(datos.values());
        }
    }

    static class RepuestoDAOEnMemoria extends RepuestoDAO {
        final Map<Integer, Repuesto> datos = new LinkedHashMap<>();

        @Override
        public void guardar(Repuesto r) {
            r.setId(datos.size() + 1);
            datos.put(r.getId(), r);
        }

        @Override
        public void eliminar(Repuesto r) {
            datos.remove(r.getId());
        }

        @Override
        public Optional<Repuesto> buscarPorId(int id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public List<Repuesto> obtenerTodos() {
            return new ArrayList<>(datos.values());
        }
    }

    static class HistorialDAOEnMemoria extends HistorialRepuestoDAO {
        final List<HistorialRepuesto> datos = new ArrayList<>();

        @Override
        public void guardar(HistorialRepuesto h) {
            datos.add(h);
        }

        @Override
        public List<HistorialRepuesto> buscarPorEquipo(int equipoId) {
            return datos.stream().filter(h -> h.getEquipoId() == equipoId).toList();
        }

        @Override
        public List<HistorialRepuesto> obtenerTodos() {
            return datos;
        }
    }

    static class EquipoDAOEnMemoria extends EquipoDAO {
        final Map<Integer, Equipo> datos = new LinkedHashMap<>();
        String ultimaConsulta;

        @Override
        public void guardar(Equipo e) {
            e.setId(datos.size() + 1);
            datos.put(e.getId(), e);
        }

        @Override
        public Equipo actualizar(Equipo e) {
            datos.put(e.getId(), e);
            return e;
        }

        @Override
        public Optional<Equipo> buscarPorId(int id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public List<Equipo> obtenerTodos() {
            ultimaConsulta = "todos";
            return new ArrayList<>(datos.values());
        }

        @Override
        public List<Equipo> obtenerPorEstado(String estado) {
            return datos.values().stream().filter(e -> estado.equals(e.getEstado())).toList();
        }

        @Override
        public List<Equipo> obtenerPorTecnico(String tecnico) {
            ultimaConsulta = "tecnico:" + tecnico;
            return datos.values().stream().filter(e -> tecnico.equals(e.getTecnicoAsignado())).toList();
        }

        @Override
        public List<Equipo> buscar(String texto, String tecnico) {
            ultimaConsulta = "buscar:" + texto + ":" + tecnico;
            return List.of();
        }
    }

    static Usuario usuario(String username, String rol, String password) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setRol(rol);
        u.setEstado("ACTIVO");
        u.setCedula("1723179071");
        u.setPassword(password);
        return u;
    }

    static Repuesto repuesto(String nombre, double costo, double publico, int stock) {
        Repuesto r = new Repuesto();
        r.setNombreRepuesto(nombre);
        r.setProveedor("Proveedor");
        r.setPrecioProveedor(costo);
        r.setPrecioPublico(publico);
        r.setStock(stock);
        return r;
    }

    static Equipo equipo(String cedula, String tecnico) {
        Equipo e = new Equipo();
        e.setCedulaCliente(cedula);
        e.setNombresCliente("Ana");
        e.setApellidosCliente("Pérez");
        e.setTipoEquipo("Laptop");
        e.setMarca("Dell");
        e.setModelo("XPS");
        e.setTecnicoAsignado(tecnico);
        e.setCostoAproximado(20);
        return e;
    }
}
