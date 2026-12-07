package com.ec.chat_backend.identity.user.application.service;

/**
 * Outbound email port used by identity and account-lifecycle use cases.
 *
 * <p>Implementations may deliver messages through SMTP, a provider API, or a test adapter.
 */
public interface EmailSender {
    /**
     * Sends an email-verification link to an account address.
     * @param toEmail recipient email address
     * @param verificationToken verification token embedded in the link
     */
    void sendVerificationEmail(String toEmail, String verificationToken);
    /**
     * Sends an account-reactivation link.
     * @param toEmail recipient email address
     * @param verificationToken reactivation token embedded in the link
     */
    void sendReactivationEmail(String toEmail, String verificationToken);
    /**
     * Sends a one-time password-reset code.
     * @param toEmail recipient email address
     * @param resetToken one-time reset code
     */
    void sendPasswordResetEmail(String toEmail, String resetToken);
    /**
     * Notifies the account owner that permanent deletion has been scheduled.
     * @param toEmail recipient email address
     * @param scheduledAt scheduled deletion timestamp
     */
    void sendDeletionScheduledEmail(String toEmail, java.time.Instant scheduledAt);
    /**
     * Notifies the account owner that scheduled deletion was cancelled.
     * @param toEmail recipient email address
     */
    void sendDeletionCancelledEmail(String toEmail);
    /**
     * Notifies the account owner that the account was inactivated.
     * @param toEmail recipient email address
     */
    void sendAccountInactivatedEmail(String toEmail);
    /**
     * Notifies the account owner that the account was reactivated.
     * @param toEmail recipient email address
     */
    void sendAccountReactivatedEmail(String toEmail);
    /**
     * Notifies the account owner that permanent deletion has completed.
     * @param toEmail recipient email address
     */
    void sendPermanentDeletionEmail(String toEmail);
}
