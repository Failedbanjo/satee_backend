/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: Entidad JPA para el control de inventario de bodega.
 * Permite almacenar repuestos y calcular márgenes de ganancia netos.
 */
package com.taller.satee_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "inventario")
public class Repuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false) private String nombreRepuesto;
    @Column(nullable = false) private String proveedor;

    private double precioProveedor;
    private double precioPublico;
    private double margenGanancia;

    public Repuesto() {}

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