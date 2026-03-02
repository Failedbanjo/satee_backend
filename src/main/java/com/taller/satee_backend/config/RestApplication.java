/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 27/02/2026
 * descripción: Clase principal de configuración para JAX-RS. Define la ruta base (/api)
 * para todos los endpoints REST del backend, separando la lógica del servidor de la vista.
 */
package com.taller.satee_backend.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api")
public class RestApplication extends Application {
}