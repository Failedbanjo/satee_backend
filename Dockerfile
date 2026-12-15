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

# Memoria: el plan gratis de Render tiene 512 MB y WildFly por defecto permite a Java usar
# 512 MB de heap + 256 MB de metaspace, por eso Render lo detenía por exceso de memoria.
# Estos límites dejan el total por debajo de 512 MB. ActiveProcessorCount=2 evita que WildFly
# cree hilos para los 8 procesadores que ve en el servidor de Render.
ENV JAVA_OPTS="-Xms64m -Xmx224m -XX:MetaspaceSize=96m -XX:MaxMetaspaceSize=160m \
 -XX:ReservedCodeCacheSize=48m -XX:MaxDirectMemorySize=32m -Xss512k \
 -XX:+UseSerialGC -XX:ActiveProcessorCount=2 \
 -Djava.net.preferIPv4Stack=true -Djava.awt.headless=true -Djboss.modules.system.pkgs=org.jboss.byteman"

# DataSource del servidor. WildFly lee DB_URL, DB_USER y DB_PASSWORD de las variables de entorno
# de Render cada vez que arranca, así la contraseña nunca queda en el código.
# También se limitan las conexiones a la base y los hilos de Undertow para ahorrar memoria.
RUN /opt/jboss/wildfly/bin/jboss-cli.sh --commands='embed-server --std-out=discard,data-source add --name=PostgresDS --jndi-name=java:jboss/datasources/PostgresDS --driver-name=postgresql.jar --connection-url=${env.DB_URL} --user-name=${env.DB_USER} --password=${env.DB_PASSWORD} --min-pool-size=0 --max-pool-size=5,/subsystem=io/worker=default:write-attribute(name=io-threads,value=2),/subsystem=io/worker=default:write-attribute(name=task-max-threads,value=16),stop-embedded-server' \
    && rm -rf /opt/jboss/wildfly/standalone/configuration/standalone_xml_history /opt/jboss/wildfly/standalone/data /opt/jboss/wildfly/standalone/log

COPY --from=compilacion /app/target/satee_backend-1.0-SNAPSHOT.war /opt/jboss/wildfly/standalone/deployments/
EXPOSE 8080
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]
