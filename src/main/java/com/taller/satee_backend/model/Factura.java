/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Entidad Factura con validación de montos y datos del cliente.
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del cliente en la factura es obligatorio")
    private String cliente;

    @NotBlank(message = "Cédula/RUC obligatorio para facturación")
    @Size(min = 10, max = 13)
    private String cedula;

    @NotBlank(message = "La fecha de emisión es obligatoria")
    private String fecha;

    @Positive(message = "El total de la factura debe ser mayor a 0")
    private double total;

    @Pattern(regexp = "^(PAGADA|PENDIENTE|ANULADA)$")
    private String estado;

    public Factura() {}

    // Getters y Setters (Sin cambios)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}