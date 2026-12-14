/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Punto único de lectura de la configuración externa (variables de entorno de Render).
 */
package com.taller.satee_backend.config;

import java.util.logging.Logger;

public final class AppConfig {

    private static final Logger LOG = Logger.getLogger(AppConfig.class.getName());

    private static final String JWT_SECRET_DESARROLLO = "clave_temporal_desarrollo_123";
    private static final String REMITENTE_POR_DEFECTO = "patinojair850@gmail.com";

    /** Duración de la sesión: 8 horas. */
    public static final long JWT_DURACION_MS = 8L * 60 * 60 * 1000;
    public static final String JWT_EMISOR = "SATEE_API";

    private static final String JWT_SECRET = leerJwtSecret();

    private AppConfig() {
    }

    public static String jwtSecret() {
        return JWT_SECRET;
    }

    public static String correoRemitente() {
        return leer("EMAIL_USER", REMITENTE_POR_DEFECTO);
    }

    /** Clave de aplicación del correo remitente; null si no está configurada. */
    public static String correoPassword() {
        return leer("EMAIL_PASS", null);
    }

    private static String leerJwtSecret() {
        String valor = leer("JWT_SECRET", null);
        if (valor == null) {
            LOG.warning("JWT_SECRET no está configurada: se usa una clave de desarrollo.");
            return JWT_SECRET_DESARROLLO;
        }
        return valor;
    }

    private static String leer(String variable, String porDefecto) {
        String valor = System.getenv(variable);
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }
}
