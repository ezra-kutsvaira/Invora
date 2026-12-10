package com.ezra_anotida.invoice_maker.service.impl;

import com.ezra_anotida.invoice_maker.service.AuthenticationMailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationMailServiceImpl implements AuthenticationMailService {

    private final JavaMailSender mailSender;
    private final String from;
    private final String frontendBaseUrl;

    public AuthenticationMailServiceImpl(
            JavaMailSender mailSender,
            @Value("${invora.mail.from:no-reply@invora.local}") String from,
            @Value("${invora.mail.frontend-base-url:http://localhost:3000}") String frontendBaseUrl
    ) {
        this.mailSender = mailSender;
        this.from = from;
        this.frontendBaseUrl = frontendBaseUrl.replaceAll("/+$", "");
    }

    @Override
    public void sendVerificationEmail(String email, String name, String rawToken) {
        send(email, "Verify your Invora email",
                "Hello " + name + ",\n\nVerify your email using this link:\n"
                        + frontendBaseUrl + "/verify-email?token=" + rawToken
                        + "\n\nIf you did not create this account, ignore this email.");
    }

    @Override
    public void sendPasswordResetEmail(String email, String name, String rawToken) {
        send(email, "Reset your Invora password",
                "Hello " + name + ",\n\nReset your password using this link:\n"
                        + frontendBaseUrl + "/reset-password?token=" + rawToken
                        + "\n\nIf you did not request this, ignore this email.");
    }

    private void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
