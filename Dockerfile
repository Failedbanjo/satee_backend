# Compilación en dos etapas: Render construye el .war a partir del código fuente,
# así el repositorio no necesita guardar archivos compilados.

# 1. Compilar y probar con Maven y Java 17
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package

# 2. Desplegar el .war en WildFly 27 con Java 17
FROM quay.io/wildfly/wildfly:27.0.1.Final-jdk17
LABEL maintainer="Alexis Jair Patiño Cisneros"
# Permite usar ${propiedad} en las anotaciones (DatabaseConfig lee los datos de la base así)
RUN /opt/jboss/wildfly/bin/jboss-cli.sh --commands="embed-server --std-out=discard,/subsystem=ee:write-attribute(name=annotation-property-replacement,value=true),stop-embedded-server" \
    && rm -rf /opt/jboss/wildfly/standalone/configuration/standalone_xml_history /opt/jboss/wildfly/standalone/data /opt/jboss/wildfly/standalone/log
COPY --from=compilacion /app/target/satee_backend-1.0-SNAPSHOT.war /opt/jboss/wildfly/standalone/deployments/
EXPOSE 8080
# Las variables DB_URL, DB_USER y DB_PASSWORD de Render se pasan a WildFly como propiedades del sistema
CMD exec /opt/jboss/wildfly/bin/standalone.sh -b 0.0.0.0 \
    "-Dsatee.db.url=${DB_URL}" "-Dsatee.db.user=${DB_USER}" "-Dsatee.db.password=${DB_PASSWORD}"
