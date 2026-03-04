/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 03/03/2026
 * descripción: Motor de envío de correos electrónicos optimizado con Variables de Entorno.
 */
package com.taller.satee_backend.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailUtil {
    // Obtenemos el correo y la clave desde las Variables de Entorno de Render
    private static final String REMITENTE = "patinojair850@gmail.com";
    private static final String PASSWORD = System.getenv("EMAIL_PASS");

    public static void enviarCorreo(String destinatario, String asunto, String mensajeHtml) throws MessagingException {
        // Verificación de seguridad rápida
        if (PASSWORD == null || PASSWORD.isEmpty()) {
            System.err.println("ERROR: La variable de entorno EMAIL_PASS no está configurada.");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2"); // Mejora compatibilidad con Java 17

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(REMITENTE, PASSWORD);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(REMITENTE));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
        message.setSubject(asunto);
        message.setContent(mensajeHtml, "text/html; charset=utf-8");

        Transport.send(message);
        System.out.println("[SATEE] Correo enviado exitosamente a: " + destinatario);
    }
}