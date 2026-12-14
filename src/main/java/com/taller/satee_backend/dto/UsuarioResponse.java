/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Vista pública de un empleado: igual a la entidad Usuario pero sin la contraseña.
 */
package com.taller.satee_backend.dto;

import com.taller.satee_backend.model.Usuario;

public class UsuarioResponse {

    private final int id;
    private final String username;
    private final String rol;
    private final String correo;
    private final String estado;
    private final String nombres;
    private final String apellidos;
    private final String cedula;
    private final String telefono;
    private final String diasTrabajo;
    private final String horasTrabajo;
    private final String sucursal;

    private UsuarioResponse(Usuario u) {
        this.id = u.getId();
        this.username = u.getUsername();
        this.rol = u.getRol();
        this.correo = u.getCorreo();
        this.estado = u.getEstado();
        this.nombres = u.getNombres();
        this.apellidos = u.getApellidos();
        this.cedula = u.getCedula();
        this.telefono = u.getTelefono();
        this.diasTrabajo = u.getDiasTrabajo();
        this.horasTrabajo = u.getHorasTrabajo();
        this.sucursal = u.getSucursal();
    }

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario);
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRol() { return rol; }
    public String getCorreo() { return correo; }
    public String getEstado() { return estado; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getNombresApellidos() { return nombres + " " + apellidos; }
    public String getCedula() { return cedula; }
    public String getTelefono() { return telefono; }
    public String getDiasTrabajo() { return diasTrabajo; }
    public String getHorasTrabajo() { return horasTrabajo; }
    public String getSucursal() { return sucursal; }
}
