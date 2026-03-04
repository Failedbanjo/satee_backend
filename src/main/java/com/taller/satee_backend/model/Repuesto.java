/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Entidad de inventario con validación de márgenes comerciales.
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "inventario")
public class Repuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Nombre del repuesto obligatorio")
    @Column(name = "nombre_repuesto", nullable = false)
    private String nombreRepuesto;

    @NotBlank(message = "Debe registrar un proveedor")
    @Column(nullable = false)
    private String proveedor;

    @Positive(message = "El precio de costo debe ser mayor a 0")
    @Column(name = "precio_proveedor")
    private double precioProveedor;

    @Positive(message = "El precio al público debe ser mayor a 0")
    @Column(name = "precio_publico")
    private double precioPublico;

    @Column(name = "margen_ganancia")
    private double margenGanancia;

    public Repuesto() {}

    // Getters y Setters (Sin cambios)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombreRepuesto() { return nombreRepuesto; }
    public void setNombreRepuesto(String nombreRepuesto) { this.nombreRepuesto = nombreRepuesto; }
    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public double getPrecioProveedor() { return precioProveedor; }
    public void setPrecioProveedor(double precioProveedor) { this.precioProveedor = precioProveedor; }
    public double getPrecioPublico() { return precioPublico; }
    public void setPrecioPublico(double precioPublico) { this.precioPublico = precioPublico; }
    public double getMargenGanancia() { return margenGanancia; }
    public void setMargenGanancia(double margenGanancia) { this.margenGanancia = margenGanancia; }
}