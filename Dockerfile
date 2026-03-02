FROM quay.io/wildfly/wildfly:27.0.1.Final-jdk17

LABEL maintainer="Alexis Jair Patiño Cisneros"

COPY target/satee_backend-1.0-SNAPSHOT.war /opt/eap/standalone/deployments/

EXPOSE 8080

CMD ["/opt/eap/bin/standalone.sh", "-b", "0.0.0.0"]