/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Configuración nativa del DataSource para despliegue en Producción (Render).
 * Utiliza enrutamiento interno para optimizar latencia y seguridad.
 */
package com.taller.satee_backend.config;

import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.enterprise.context.ApplicationScoped;

@DataSourceDefinition(
        name = "java:global/PostgresDS",
        className = "org.postgresql.ds.PGSimpleDataSource",
        url = "jdbc:postgresql://dpg-d6ii1ds50q8c73b5gtfg-a:5432/satee_db",
        user = "satee_db_user",
        password = "SXzoI9Cm2zAKZRDsiFNjOLnoNsVpbtjD"
)
@ApplicationScoped
public class DatabaseConfig {

}