/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: DataSource de PostgreSQL. Los datos de conexión vienen de las variables de entorno
 * DB_URL, DB_USER y DB_PASSWORD (configuradas en Render), así la contraseña no queda en el código.
 * El Dockerfile las combina en la propiedad del sistema satee.db.url (usuario y contraseña van como
 * parámetros de la URL JDBC) y activa annotation-property-replacement para que se reemplace aquí.
 */
package com.taller.satee_backend.config;

import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.enterprise.context.ApplicationScoped;

@DataSourceDefinition(
        name = "java:global/PostgresDS",
        className = "org.postgresql.ds.PGSimpleDataSource",
        url = "${satee.db.url}"
)
@ApplicationScoped
public class DatabaseConfig {

}
