/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 02/03/2026
 * descripción: Configuración nativa del DataSource para WildFly en Jakarta EE.
 * Define un puente de conexión directo (JNDI) hacia la base de datos PostgreSQL
 * alojada en Render, evitando que el servidor utilice su base H2 en memoria por defecto.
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