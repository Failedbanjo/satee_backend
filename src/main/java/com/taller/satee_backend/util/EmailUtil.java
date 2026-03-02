/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 01/03/2026
 * descripción: Motor de envío de correos electrónicos usando Gmail SMTP.
 */
package com.taller.satee_backend.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailUtil {
    private static final String REMITENTE = "patinojair850@gmail.com";
    private static final String PASSWORD = "nrwn ndbz tfbp rtpi";

    public static void enviarCorreo(String destinatario, String asunto, String mensajeHtml) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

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
        System.out.println("📧 [SATEE] Correo enviado a: " + destinatario);
    }
}