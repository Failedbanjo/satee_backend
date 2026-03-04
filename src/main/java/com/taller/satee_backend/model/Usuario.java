/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Entidad JPA blindada con validaciones Jakarta para seguridad de cuentas.
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 20)
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(regexp = "^(PROPIETARIO|TECNICO)$", message = "Rol no permitido")
    @Column(nullable = false)
    private String rol;

    @Email(message = "Formato de correo inválido")
    private String correo = "sin-correo@satee.com";

    @Pattern(regexp = "^(ACTIVO|INACTIVO)$", message = "Estado no válido")
    private String estado = "ACTIVO";

    @NotBlank(message = "Los nombres son obligatorios")
    @Column(nullable = false)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Column(nullable = false)
    private String apellidos;

    @NotBlank(message = "La cédula es obligatoria")
    @Size(min = 10, max = 13)
    @Column(nullable = false)
    private String cedula;

    @NotBlank(message = "El teléfono es obligatorio")
    @Column(nullable = false)
    private String telefono;

    @Column(name = "dias_trabajo") private String diasTrabajo;
    @Column(name = "horas_trabajo") private String horasTrabajo;

    @NotBlank(message = "La sucursal es obligatoria")
    @Column(nullable = false)
    private String sucursal;

    public Usuario() {}

    public String getNombresApellidos() {
        return this.nombres + " " + this.apellidos;
    }

    // Getters y Setters (Sin cambios)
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