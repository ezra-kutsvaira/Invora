package com.ezra_anotida.invoice_maker.event;

import com.ezra_anotida.invoice_maker.service.AuthenticationMailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AuthenticationMailEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationMailEventListener.class);

    private final AuthenticationMailService mailService;

    public AuthenticationMailEventListener(AuthenticationMailService mailService) {
        this.mailService = mailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendVerification(UserRegisteredEvent event) {
        try {
            mailService.sendVerificationEmail(event.email(), event.name(), event.rawToken());
        } catch (RuntimeException exception) {
            LOGGER.error("Failed to send email verification message", exception);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendPasswordReset(PasswordResetRequestedEvent event) {
        try {
            mailService.sendPasswordResetEmail(event.email(), event.name(), event.rawToken());
        } catch (RuntimeException exception) {
            LOGGER.error("Failed to send password reset message", exception);
        }
    }
}
