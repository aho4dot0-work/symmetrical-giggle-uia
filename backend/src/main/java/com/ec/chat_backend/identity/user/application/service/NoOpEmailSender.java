package com.ec.chat_backend.identity.user.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Development fallback that records email-delivery attempts without contacting an SMTP server.
 *
 * <p>Secret verification and reset tokens are deliberately excluded from log messages.
 */
@Component
public class NoOpEmailSender implements EmailSender {
    /** Logger for non-sensitive delivery-attempt summaries. */
    private static final Logger log = LoggerFactory.getLogger(NoOpEmailSender.class);

    /**
     * Records that verification email delivery was skipped without logging the token.
     * @param toEmail recipient email address
     * @param verificationToken verification token (intentionally not logged)
     */
    @Override
    public void sendVerificationEmail(String toEmail, String verificationToken) {
        log.info("[NO-OP] Verification email delivery skipped for {}", toEmail);
    }

    /**
     * Records that reactivation email delivery was skipped without logging the token.
     * @param toEmail recipient email address
     * @param verificationToken reactivation token (intentionally not logged)
     */
    @Override
    public void sendReactivationEmail(String toEmail, String verificationToken) {
        log.info("[NO-OP] Reactivation email delivery skipped for {}", toEmail);
    }

    /**
     * Records that password-reset email delivery was skipped without logging the OTP.
     * @param toEmail recipient email address
     * @param resetToken reset code (intentionally not logged)
     */
    @Override
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        log.info("[NO-OP] Password-reset email delivery skipped for {}", toEmail);
    }

    /**
     * Records that deletion-scheduled email delivery was skipped.
     * @param toEmail recipient email address
     * @param scheduledAt scheduled deletion timestamp
     */
    @Override
    public void sendDeletionScheduledEmail(String toEmail, java.time.Instant scheduledAt) {
        log.info("[NO-OP] Sending deletion scheduled email to {} for {}", toEmail, scheduledAt);
    }

    /** @param toEmail recipient email address */
    @Override
    public void sendDeletionCancelledEmail(String toEmail) {
        log.info("[NO-OP] Sending deletion cancelled email to {}", toEmail);
    }

    /** @param toEmail recipient email address */
    @Override
    public void sendAccountInactivatedEmail(String toEmail) {
        log.info("[NO-OP] Sending account inactivated email to {}", toEmail);
    }

    /** @param toEmail recipient email address */
    @Override
    public void sendAccountReactivatedEmail(String toEmail) {
        log.info("[NO-OP] Sending account reactivated email to {}", toEmail);
    }

    /** @param toEmail recipient email address */
    @Override
    public void sendPermanentDeletionEmail(String toEmail) {
        log.info("[NO-OP] Sending permanent deletion email to {}", toEmail);
    }
}
