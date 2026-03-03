/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: Entidad JPA que representa los equipos ingresados al taller.
 * Mapea directamente a la tabla 'equipos' e incluye el flujo completo
 * de reparación (cliente, diagnóstico y facturación).
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "equipos")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nombres_cliente", nullable = false) private String nombresCliente;
    @Column(name = "apellidos_cliente", nullable = false) private String apellidosCliente;
    @Column(name = "cedula_cliente", nullable = false) private String cedulaCliente;
    @Column(name = "telefono_cliente", nullable = false) private String telefonoCliente;

    @Column(name = "tipo_equipo", nullable = false) private String tipoEquipo;
    @Column(nullable = false) private String marca;
    @Column(nullable = false) private String modelo;
    private String serie;

    @Column(name = "problema_reportado", nullable = false, length = 500) private String problemaReportado;
    @Column(name = "descripcion_reparacion", length = 1000) private String descripcionReparacion;

    @Column(name = "costo_aproximado") private double costoAproximado;
    private String estado;
    @Column(name = "tecnico_asignado") private String tecnicoAsignado;

    public Equipo() {}

    // Getters y Setters permanecen igual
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
}