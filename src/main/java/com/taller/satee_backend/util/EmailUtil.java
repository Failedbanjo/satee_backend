/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Envío de correos HTML por SMTP de Gmail con las credenciales de AppConfig.
 */
package com.taller.satee_backend.util;

import com.taller.satee_backend.config.AppConfig;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.logging.Logger;

public final class EmailUtil {

    private static final Logger LOG = Logger.getLogger(EmailUtil.class.getName());

    private EmailUtil() {
    }

    /**
     * Envía un correo HTML.
     *
     * @throws MessagingException si el correo no está configurado o el envío falla
     */
    public static void enviarCorreo(String destinatario, String asunto, String mensajeHtml) throws MessagingException {
        String remitente = AppConfig.correoRemitente();
        String password = AppConfig.correoPassword();
        if (password == null) {
            throw new MessagingException("La variable de entorno EMAIL_PASS no está configurada.");
        }

        Session session = Session.getInstance(propiedadesSmtp(), new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(remitente, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(remitente));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
        message.setSubject(asunto);
        message.setContent(mensajeHtml, "text/html; charset=utf-8");

        Transport.send(message);
        LOG.info(() -> "Correo enviado a " + destinatario);
    }

    private static Properties propiedadesSmtp() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        return props;
    }
}
