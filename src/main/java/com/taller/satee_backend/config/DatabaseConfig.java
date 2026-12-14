/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: DataSource de PostgreSQL. Los datos de conexión vienen de las variables de entorno
 * DB_URL, DB_USER y DB_PASSWORD (configuradas en Render), así la contraseña no queda en el código.
 * El Dockerfile las entrega a WildFly como propiedades del sistema (satee.db.*) y activa
 * annotation-property-replacement para que se reemplacen en esta anotación.
 */
package com.taller.satee_backend.config;

import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.enterprise.context.ApplicationScoped;

@DataSourceDefinition(
        name = "java:global/PostgresDS",
        className = "org.postgresql.ds.PGSimpleDataSource",
        url = "${satee.db.url}",
        user = "${satee.db.user}",
        password = "${satee.db.password}"
)
@ApplicationScoped
public class DatabaseConfig {

}
