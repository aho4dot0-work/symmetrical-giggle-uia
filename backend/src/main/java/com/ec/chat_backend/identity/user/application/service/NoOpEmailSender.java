package com.ec.chat_backend.identity.user.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NoOpEmailSender implements EmailSender {
    private static final Logger log = LoggerFactory.getLogger(NoOpEmailSender.class);

    @Override
    public void sendVerificationEmail(String toEmail, String verificationToken) {
        log.info("[NO-OP] Sending verification email to {} with token {}", toEmail, verificationToken);
    }

    @Override
    public void sendReactivationEmail(String toEmail, String verificationToken) {
        log.info("[NO-OP] Sending reactivation email to {} with token {}", toEmail, verificationToken);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        log.info("[NO-OP] Sending password reset email to {} with token {}", toEmail, resetToken);
    }

    @Override
    public void sendDeletionScheduledEmail(String toEmail, java.time.Instant scheduledAt) {
        log.info("[NO-OP] Sending deletion scheduled email to {} for {}", toEmail, scheduledAt);
    }

    @Override
    public void sendDeletionCancelledEmail(String toEmail) {
        log.info("[NO-OP] Sending deletion cancelled email to {}", toEmail);
    }

    @Override
    public void sendAccountInactivatedEmail(String toEmail) {
        log.info("[NO-OP] Sending account inactivated email to {}", toEmail);
    }

    @Override
    public void sendAccountReactivatedEmail(String toEmail) {
        log.info("[NO-OP] Sending account reactivated email to {}", toEmail);
    }

    @Override
    public void sendPermanentDeletionEmail(String toEmail) {
        log.info("[NO-OP] Sending permanent deletion email to {}", toEmail);
    }
}
