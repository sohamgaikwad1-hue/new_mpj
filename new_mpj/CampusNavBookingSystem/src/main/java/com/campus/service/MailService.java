package com.campus.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class MailService {
    public boolean sendVerificationCode(String email, String code, String purpose) {
        System.out.println("[Campus Mail] To: " + email + " | " + purpose + " verification code: " + code);

        String host = System.getenv("CAMPUS_SMTP_HOST");
        String port = System.getenv().getOrDefault("CAMPUS_SMTP_PORT", "587");
        String username = System.getenv("CAMPUS_SMTP_USER");
        String password = System.getenv("CAMPUS_SMTP_PASSWORD");

        if (host == null || host.isBlank() || username == null || password == null) {
            System.out.println("[Campus Mail] SMTP not configured; code is available in this local log only.");
            return false;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
            message.setSubject("Intelligent Campus " + purpose + " Verification Code");
            message.setText("Your " + purpose.toLowerCase() + " verification code is: " + code);
            Transport.send(message);
            System.out.println("[Campus Mail] SMTP sent successfully to " + email + ".");
            return true;
        } catch (MessagingException e) {
            System.out.println("[Campus Mail] SMTP failed for " + email + ": " + e.getMessage());
            return false;
        }
    }
}
