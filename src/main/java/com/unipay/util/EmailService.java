package com.unipay.util;

import com.unipay.db.DBConfig;

import javax.mail.Authenticator;
import javax.activation.DataSource;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;
import java.util.Properties;

public class EmailService {
    public boolean sendEmail(String to, String subject, String body) {
        String host = DBConfig.getSmtpHost();
        String user = DBConfig.getSmtpUser();
        String password = DBConfig.getSmtpPassword();
        String from = DBConfig.getSmtpFrom();
        int port = DBConfig.getSmtpPort();
        boolean tls = DBConfig.isSmtpTls();
        boolean ssl = DBConfig.isSmtpSsl();

        if (host == null || host.trim().isEmpty()) {
            System.out.println("SMTP not configured. Skipping email to " + to);
            return false;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", String.valueOf(user != null && !user.trim().isEmpty()));
        props.put("mail.smtp.starttls.enable", String.valueOf(tls));
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        if (ssl) {
            props.put("mail.smtp.socketFactory.port", String.valueOf(port));
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        }

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                if (user == null || user.trim().isEmpty()) {
                    return null;
                }
                return new PasswordAuthentication(user, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            String fromAddress = from != null && !from.trim().isEmpty() ? from : (user != null ? user : "no-reply@unipay.local");
            message.setFrom(new InternetAddress(fromAddress));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            return true;
        } catch (MessagingException ex) {
            System.out.println("Email send failed: " + ex.getMessage());
            return false;
        }
    }

    public boolean sendEmailWithAttachment(String to, String subject, String body, String filename,
                                           byte[] content, String contentType) {
        String host = DBConfig.getSmtpHost();
        String user = DBConfig.getSmtpUser();
        String password = DBConfig.getSmtpPassword();
        String from = DBConfig.getSmtpFrom();
        int port = DBConfig.getSmtpPort();
        boolean tls = DBConfig.isSmtpTls();
        boolean ssl = DBConfig.isSmtpSsl();

        if (host == null || host.trim().isEmpty()) {
            System.out.println("SMTP not configured. Skipping email to " + to);
            return false;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", String.valueOf(user != null && !user.trim().isEmpty()));
        props.put("mail.smtp.starttls.enable", String.valueOf(tls));
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        if (ssl) {
            props.put("mail.smtp.socketFactory.port", String.valueOf(port));
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        }

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                if (user == null || user.trim().isEmpty()) {
                    return null;
                }
                return new PasswordAuthentication(user, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            String fromAddress = from != null && !from.trim().isEmpty() ? from : (user != null ? user : "no-reply@unipay.local");
            message.setFrom(new InternetAddress(fromAddress));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(body);

            MimeBodyPart attachmentPart = new MimeBodyPart();
            DataSource source = new ByteArrayDataSource(content, contentType);
            attachmentPart.setDataHandler(new javax.activation.DataHandler(source));
            attachmentPart.setFileName(filename);

            MimeMultipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(attachmentPart);
            message.setContent(multipart);

            Transport.send(message);
            return true;
        } catch (MessagingException ex) {
            System.out.println("Email send failed: " + ex.getMessage());
            return false;
        }
    }
}
