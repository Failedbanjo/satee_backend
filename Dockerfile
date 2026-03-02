# 1. Usamos una imagen oficial de WildFly con Java 17
FROM quay.io/wildfly/wildfly:27.0.1.Final-jdk17

# 2. Definimos el autor del despliegue
LABEL maintainer="Alexis Jair Patiño Cisneros"

# 3. Copiamos el archivo .war a la carpeta correcta
COPY target/satee_backend-1.0-SNAPSHOT.war /opt/jboss/wildfly/standalone/deployments/

# 4. Exponemos el puerto 8080
EXPOSE 8080

# 5. Arrancamos WildFly usando la ruta correcta
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]