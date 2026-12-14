/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: DataSource de PostgreSQL. Los datos de conexión se leen de las variables de entorno
 * DB_URL, DB_USER y DB_PASSWORD (configuradas en Render), así la contraseña no queda en el código.
 * WildFly reemplaza las expresiones ${env.*} porque el Dockerfile activa annotation-property-replacement.
 */
package com.taller.satee_backend.config;

import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.enterprise.context.ApplicationScoped;

@DataSourceDefinition(
        name = "java:global/PostgresDS",
        className = "org.postgresql.ds.PGSimpleDataSource",
        url = "${env.DB_URL}",
        user = "${env.DB_USER}",
        password = "${env.DB_PASSWORD}"
)
@ApplicationScoped
public class DatabaseConfig {

}
