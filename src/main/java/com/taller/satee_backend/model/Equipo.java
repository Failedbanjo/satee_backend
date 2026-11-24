/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Entidad para equipos con validación de integridad técnica.
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "equipos")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Nombre del cliente requerido")
    @Column(name = "nombres_cliente", nullable = false) private String nombresCliente;

    @NotBlank(message = "Apellido del cliente requerido")
    @Column(name = "apellidos_cliente", nullable = false) private String apellidosCliente;

    @NotBlank(message = "Cédula del cliente requerida")
    @Column(name = "cedula_cliente", nullable = false) private String cedulaCliente;

    @Column(name = "telefono_cliente", nullable = false) private String telefonoCliente;

    @NotBlank(message = "El tipo de equipo es obligatorio")
    @Column(name = "tipo_equipo", nullable = false) private String tipoEquipo;

    @NotBlank(message = "La marca es obligatoria")
    @Column(nullable = false) private String marca;

    @NotBlank(message = "El modelo es obligatorio")
    @Column(nullable = false) private String modelo;

    // CORRECCIÓN: El número de serie ahora es opcional y permite repetidos
    @Column(name = "serie", nullable = true)
    private String serie;

    @Size(max = 500)
    @NotBlank(message = "Debe reportar el problema inicial")
    @Column(name = "problema_reportado", nullable = false, length = 500) private String problemaReportado;

    @Size(max = 1000)
    @Column(name = "descripcion_reparacion", length = 1000) private String descripcionReparacion;

    @PositiveOrZero(message = "El costo no puede ser negativo")
    @Column(name = "costo_aproximado") private double costoAproximado;

    @Pattern(regexp = "^(INGRESADO|EN REPARACION|REPARADO|ENTREGADO)$")
    private String estado;

    @Column(name = "tecnico_asignado") private String tecnicoAsignado;

    // NUEVO: correo opcional del cliente para enviar el comprobante
    @Column(name = "correo_cliente") private String correoCliente;

    public Equipo() {}

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombresCliente() { return nombresCliente; }
    public void setNombresCliente(String nombresCliente) { this.nombresCliente = nombresCliente; }
    public String getApellidosCliente() { return apellidosCliente; }
    public void setApellidosCliente(String apellidosCliente) { this.apellidosCliente = apellidosCliente; }
    public String getCedulaCliente() { return cedulaCliente; }
    public void setCedulaCliente(String cedulaCliente) { this.cedulaCliente = cedulaCliente; }
    public String getTelefonoCliente() { return telefonoCliente; }
    public void setTelefonoCliente(String telefonoCliente) { this.telefonoCliente = telefonoCliente; }
    public String getTipoEquipo() { return tipoEquipo; }
    public void setTipoEquipo(String tipoEquipo) { this.tipoEquipo = tipoEquipo; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    public String getProblemaReportado() { return problemaReportado; }
    public void setProblemaReportado(String problemaReportado) { this.problemaReportado = problemaReportado; }
    public String getDescripcionReparacion() { return descripcionReparacion; }
    public void setDescripcionReparacion(String descripcionReparacion) { this.descripcionReparacion = descripcionReparacion; }
    public double getCostoAproximado() { return costoAproximado; }
    public void setCostoAproximado(double costoAproximado) { this.costoAproximado = costoAproximado; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getTecnicoAsignado() { return tecnicoAsignado; }
    public void setTecnicoAsignado(String tecnicoAsignado) { this.tecnicoAsignado = tecnicoAsignado; }
    public String getCorreoCliente() { return correoCliente; }
    public void setCorreoCliente(String correoCliente) { this.correoCliente = correoCliente; }
}
