# Compilación en dos etapas: Render construye el .war a partir del código fuente,
# así el repositorio no necesita guardar archivos compilados.

# 1. Compilar y probar con Maven y Java 17
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package \
    && mvn -q -B dependency:copy -Dartifact=org.postgresql:postgresql:42.7.2 -DoutputDirectory=/app/driver

# 2. Desplegar en WildFly 27 con Java 17
FROM quay.io/wildfly/wildfly:27.0.1.Final-jdk17
LABEL maintainer="Alexis Jair Patiño Cisneros"

# Driver de PostgreSQL (se despliega como driver JDBC con el nombre "postgresql.jar")
COPY --from=compilacion /app/driver/postgresql-42.7.2.jar /opt/jboss/wildfly/standalone/deployments/postgresql.jar

# DataSource del servidor. WildFly lee DB_URL, DB_USER y DB_PASSWORD de las variables de entorno
# de Render cada vez que arranca, así la contraseña nunca queda en el código.
RUN /opt/jboss/wildfly/bin/jboss-cli.sh --commands='embed-server --std-out=discard,data-source add --name=PostgresDS --jndi-name=java:jboss/datasources/PostgresDS --driver-name=postgresql.jar --connection-url=${env.DB_URL} --user-name=${env.DB_USER} --password=${env.DB_PASSWORD},stop-embedded-server' \
    && rm -rf /opt/jboss/wildfly/standalone/configuration/standalone_xml_history /opt/jboss/wildfly/standalone/data /opt/jboss/wildfly/standalone/log

COPY --from=compilacion /app/target/satee_backend-1.0-SNAPSHOT.war /opt/jboss/wildfly/standalone/deployments/
EXPOSE 8080
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]
