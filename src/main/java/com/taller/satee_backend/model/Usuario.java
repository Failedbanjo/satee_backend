/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: Entidad JPA que define a los usuarios del sistema (Propietarios y Soporte).
 * Incluye atributos operativos como sucursal y horarios asignados.
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false) private String username;
    @Column(nullable = false) private String password;
    @Column(nullable = false) private String rol;

    private String correo = "sin-correo@satee.com";
    private String estado = "Activo";

    @Column(nullable = false) private String nombres;
    @Column(nullable = false) private String apellidos;
    @Column(nullable = false) private String cedula;
    @Column(nullable = false) private String telefono;

    @Column(name = "dias_trabajo") private String diasTrabajo;
    @Column(name = "horas_trabajo") private String horasTrabajo;
    @Column(nullable = false) private String sucursal;

    public Usuario() {}

    public String getNombresApellidos() {
        return this.nombres + " " + this.apellidos;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDiasTrabajo() { return diasTrabajo; }
    public void setDiasTrabajo(String diasTrabajo) { this.diasTrabajo = diasTrabajo; }
    public String getHorasTrabajo() { return horasTrabajo; }
    public void setHorasTrabajo(String horasTrabajo) { this.horasTrabajo = horasTrabajo; }
    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }
}