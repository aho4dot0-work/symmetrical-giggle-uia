package com.ec.chat_backend.identity.user.application.service;

public interface EmailSender {
    void sendVerificationEmail(String toEmail, String verificationToken);
    void sendReactivationEmail(String toEmail, String verificationToken);
    void sendPasswordResetEmail(String toEmail, String resetToken);
    void sendDeletionScheduledEmail(String toEmail, java.time.Instant scheduledAt);
    void sendDeletionCancelledEmail(String toEmail);
    void sendAccountInactivatedEmail(String toEmail);
    void sendAccountReactivatedEmail(String toEmail);
    void sendPermanentDeletionEmail(String toEmail);
}
