# 1. Usamos una imagen oficial de WildFly con Java 17 (la que usas en tu carrera)
FROM quay.io/wildfly/wildfly:27.0.1.Final-jdk17

# 2. Definimos el autor del despliegue
LABEL maintainer="Alexis Jair Patiño Cisneros"

# 3. Copiamos el archivo .war que genera Maven al servidor
# Asegúrate de que el nombre coincida con el que aparece en tu carpeta /target/
COPY target/satee_backend-1.0-SNAPSHOT.war /opt/eap/standalone/deployments/

# 4. Exponemos el puerto 8080 que es el que usa WildFly por defecto
EXPOSE 8080

# 5. Arrancamos WildFly en modo standalone y permitiendo conexiones externas
CMD ["/opt/eap/bin/standalone.sh", "-b", "0.0.0.0"]