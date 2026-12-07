package com.ec.chat_backend.identity.user.application.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;

import com.ec.chat_backend.identity.user.domain.exception.MailDeliveryException;

/**
 * Sends account-verification, recovery, and lifecycle notifications through Spring's mail client.
 *
 * <p>This SMTP-backed implementation is excluded from the {@code test} profile.
 */
@Profile("!test")
@Component
@Primary
public class SpringMailEmailSender implements EmailSender {

    /** Logger for mail-delivery outcomes; token values are not logged. */
    private static final Logger log = LoggerFactory.getLogger(SpringMailEmailSender.class);
    /** Spring mail client used to submit MIME messages. */
    private final JavaMailSender mailSender;
    /** Configured sender address used in outbound messages. */
    private final String fromEmail;
    /** Public application base URL used to construct account-action links. */
    private final String baseUrl;

    /**
     * Creates the SMTP sender with mail transport and public-link configuration.
     * @param mailSender Spring mail transport client
     * @param fromEmail configured sender address
     * @param publicBaseUrl public application URL used in email links
     */
    public SpringMailEmailSender(JavaMailSender mailSender, 
                                @Value("${app.mail.from}") String fromEmail,
                                @Value("${app.public-base-url}") String publicBaseUrl) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        // Normalize baseUrl by removing trailing slash if present
        this.baseUrl = (publicBaseUrl != null && publicBaseUrl.endsWith("/")) 
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) 
                : publicBaseUrl;
        log.info("SpringMailEmailSender initialized: fromEmail={}, publicBaseUrl={} (normalized to {})", 
                fromEmail, publicBaseUrl, this.baseUrl);
    }

    /**
     * Sends a verification email containing a link to the email-verification endpoint.
     * @param toEmail recipient email address
     * @param verificationToken verification token embedded in the link
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendVerificationEmail(String toEmail, String verificationToken) {
        log.info("Preparing verification email for {}. Using base URL: {}", toEmail, baseUrl);
        String verificationLink = baseUrl + "/api/v1/auth/verify-email?token=" + verificationToken;
        
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Verify your VDSpace account");
            
            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Verify your account</h2>" +
                    "<p>Thank you for signing up for VDSpace! Please click the button below to verify your email address and activate your account:</p>" +
                    "<div style=\"margin: 32px 0;\">" +
                    "<a href=\"" + verificationLink + "\" style=\"background-color: #000000; color: #ffffff; padding: 12px 24px; text-decoration: none; border-radius: 8px; font-weight: bold; display: inline-block;\">Verify Account</a>" +
                    "</div>" +
                    "<p>If the button above doesn't work, you can also copy and paste the following link into your browser:</p>" +
                    "<p style=\"word-break: break-all; color: #666;\">" + verificationLink + "</p>" +
                    "<hr style=\"border: none; border-top: 1px solid #eee; margin: 32px 0;\">" +
                    "<p style=\"font-size: 12px; color: #999;\">If you didn't request this, you can safely ignore this email.</p>" +
                    "</body></html>";
            
            String plainText = "Verify your account\n\n" +
                    "Thank you for signing up for VDSpace! Please click the following link to verify your email and activate your account:\n\n" +
                    verificationLink + "\n\n" +
                    "If you didn't request this, you can safely ignore this email.";
            
            helper.setText(plainText, htmlContent);
            
            log.info("Sending verification email to {}...", toEmail);
            mailSender.send(mimeMessage);
            log.info("Verification email successfully sent to {}", toEmail);
        } catch (MessagingException | MailException | UnsupportedEncodingException e) {
            log.error("Failed to send verification email to {}: {}. Base URL used: {}", 
                    toEmail, e.getMessage(), baseUrl);
            throw new MailDeliveryException("Email delivery failed. Please check SMTP configuration.", e);
        }
    }

    /**
     * Sends an account-reactivation link to the account owner.
     * @param toEmail recipient email address
     * @param verificationToken reactivation token embedded in the link
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendReactivationEmail(String toEmail, String verificationToken) {
        log.info("Preparing reactivation email for {}. Using base URL: {}", toEmail, baseUrl);
        String reactivationLink = baseUrl + "/api/v1/auth/verify-email?token=" + verificationToken;

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Reactivate your VDSpace account");

            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Welcome back!</h2>" +
                    "<p>We received a request to reactivate your VDSpace account. Please click the button below to restore your account to active state:</p>" +
                    "<div style=\"margin: 32px 0;\">" +
                    "<a href=\"" + reactivationLink + "\" style=\"background-color: #2563EB; color: #ffffff; padding: 12px 24px; text-decoration: none; border-radius: 8px; font-weight: bold; display: inline-block;\">Reactivate Account</a>" +
                    "</div>" +
                    "<p>If the button above doesn't work, you can also copy and paste the following link into your browser:</p>" +
                    "<p style=\"word-break: break-all; color: #666;\">" + reactivationLink + "</p>" +
                    "<hr style=\"border: none; border-top: 1px solid #eee; margin: 32px 0;\">" +
                    "<p style=\"font-size: 12px; color: #999;\">If you didn't request this reactivation, your account might still be inactive or scheduled for deletion. No changes have been made yet.</p>" +
                    "</body></html>";

            String plainText = "Reactivate your account\n\n" +
                    "We received a request to reactivate your VDSpace account. Please click the following link to restore your account to active state:\n\n" +
                    reactivationLink + "\n\n" +
                    "If you didn't request this, you can safely ignore this email.";

            helper.setText(plainText, htmlContent);

            log.info("Sending reactivation email to {}...", toEmail);
            mailSender.send(mimeMessage);
            log.info("Reactivation email successfully sent to {}", toEmail);
        } catch (MessagingException | MailException | UnsupportedEncodingException e) {
            log.error("Failed to send reactivation email to {}: {}. Base URL used: {}",
                    toEmail, e.getMessage(), baseUrl);
            throw new MailDeliveryException("Email delivery failed. Please check SMTP configuration.", e);
        } catch (Exception e) {
            log.error("Unexpected error while sending reactivation email to {}: {}", toEmail, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Sends the one-time code required to verify a password-reset request.
     * @param toEmail recipient email address
     * @param resetToken one-time password-reset code
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        log.info("Preparing password reset email for {}. Using base URL: {}", toEmail, baseUrl);
        
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Reset your VDSpace password");
            
            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Password Reset Request</h2>" +
                    "<p>Your VDSpace password reset code is:</p>" +
                    "<div style=\"margin: 32px 0; font-size: 32px; font-weight: bold; letter-spacing: 4px; color: #000;\">" +
                    resetToken +
                    "</div>" +
                    "<p>Enter this code in the app to reset your password.</p>" +
                    "<hr style=\"border: none; border-top: 1px solid #eee; margin: 32px 0;\">" +
                    "<p style=\"font-size: 12px; color: #999;\">If you didn't request this, you can safely ignore this email.</p>" +
                    "</body></html>";
            
            String plainText = "Your VDSpace password reset code is: " + resetToken + "\n\n" +
                            "Enter this code in the app to reset your password.\n\n" +
                            "If you didn't request this, you can safely ignore this email.";
            
            helper.setText(plainText, htmlContent);
            
            log.info("Sending password reset email to {}...", toEmail);
            mailSender.send(mimeMessage);
            log.info("Password reset email successfully sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
            throw new MailDeliveryException("Email delivery failed. Please check SMTP configuration.", e);
        }
    }

    /**
     * Sends the account owner the scheduled permanent-deletion date.
     * @param toEmail recipient email address
     * @param scheduledAt scheduled deletion timestamp
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendDeletionScheduledEmail(String toEmail, java.time.Instant scheduledAt) {
        log.info("Preparing deletion scheduled email for {}. Scheduled at: {}", toEmail, scheduledAt);
        String cancelLink = baseUrl + "/api/v1/auth/cancel-deletion-link?email=" + toEmail;
        
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Account deletion scheduled - VDSpace");
            
            String dateStr = java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                    .withZone(java.time.ZoneId.of("UTC"))
                    .format(scheduledAt);

            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Account deletion scheduled</h2>" +
                    "<p>Your VDSpace account has been scheduled for automatic deletion on <b>" + dateStr + "</b>.</p>" +
                    "<p>Your account remains fully usable until this date. You can cancel this request at any time before the deadline by clicking the button below:</p>" +
                    "<div style=\"margin: 32px 0;\">" +
                    "<a href=\"" + cancelLink + "\" style=\"background-color: #2563EB; color: #ffffff; padding: 12px 24px; text-decoration: none; border-radius: 8px; font-weight: bold; display: inline-block;\">Cancel Auto-delete</a>" +
                    "</div>" +
                    "<p>If the button above doesn't work, you can also copy and paste the following link into your browser:</p>" +
                    "<p style=\"word-break: break-all; color: #666;\">" + cancelLink + "</p>" +
                    "<hr style=\"border: none; border-top: 1px solid #eee; margin: 32px 0;\">" +
                    "<p style=\"font-size: 12px; color: #999;\">If you didn't request this, please sign in to your account and change your password immediately.</p>" +
                    "</body></html>";
            
            String plainText = "Account deletion scheduled\n\n" +
                    "Your VDSpace account has been scheduled for automatic deletion on " + dateStr + ".\n" +
                    "Your account remains fully usable until this date. You can cancel this request at any time before the deadline.\n\n" +
                    "Cancel Auto-delete link: " + cancelLink;
            
            helper.setText(plainText, htmlContent);
            
            log.info("Sending deletion scheduled email to {}...", toEmail);
            mailSender.send(mimeMessage);
            log.info("Deletion scheduled email sent to {}", toEmail);
        } catch (MessagingException | MailException | UnsupportedEncodingException e) {
            log.error("Failed to send deletion scheduled email to {}: {}", toEmail, e.getMessage());
            throw new MailDeliveryException("Email delivery failed. Please check SMTP configuration.", e);
        }
    }

    /**
     * Notifies the account owner that scheduled deletion was cancelled.
     * @param toEmail recipient email address
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendDeletionCancelledEmail(String toEmail) {
        log.info("Preparing deletion cancelled email for {}", toEmail);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Account deletion cancelled - VDSpace");
            
            String text = "Your VDSpace account deletion request has been successfully cancelled. Your account is now fully active.\n\n" +
                        "If you didn't perform this action, please secure your account immediately.\n\n" +
                        "Thank you for staying with us!";
            helper.setText(text);
            
            log.info("Sending deletion cancelled email to {}...", toEmail);
            mailSender.send(mimeMessage);
            log.info("Deletion cancelled email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send deletion cancelled email to {}: {}", toEmail, e.getMessage());
            throw new MailDeliveryException("Email delivery failed. Please check SMTP configuration.", e);
        }
    }

    /**
     * Notifies the account owner that the account was inactivated.
     * @param toEmail recipient email address
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendAccountInactivatedEmail(String toEmail) {
        log.info("Preparing account inactivated email for {}", toEmail);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Account inactivated - VDSpace");

            String dateStr = java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                    .withZone(java.time.ZoneId.of("UTC"))
                    .format(java.time.Instant.now());

            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Account Inactivated</h2>" +
                    "<p>Your VDSpace account was inactivated on <b>" + dateStr + "</b>.</p>" +
                    "<p>While inactivated, your profile is hidden and you will not receive notifications. You can reactivate your account at any time by signing in and requesting a reactivation link.</p>" +
                    "<hr style=\"border: none; border-top: 1px solid #eee; margin: 32px 0;\">" +
                    "<p style=\"font-size: 12px; color: #999;\">If you didn't perform this action, please secure your account immediately.</p>" +
                    "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            log.info("Account inactivated email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send account inactivated email to {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Notifies the account owner that the account was reactivated.
     * @param toEmail recipient email address
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendAccountReactivatedEmail(String toEmail) {
        log.info("Preparing account reactivated email for {}", toEmail);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Account reactivated - VDSpace");

            String dateStr = java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                    .withZone(java.time.ZoneId.of("UTC"))
                    .format(java.time.Instant.now());

            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Welcome Back!</h2>" +
                    "<p>Your VDSpace account was successfully reactivated on <b>" + dateStr + "</b>.</p>" +
                    "<p>You now have full access to all features again.</p>" +
                    "<div style=\"margin: 32px 0;\">" +
                    "<a href=\"" + baseUrl + "\" style=\"background-color: #000000; color: #ffffff; padding: 12px 24px; text-decoration: none; border-radius: 8px; font-weight: bold; display: inline-block;\">Go to VDSpace</a>" +
                    "</div>" +
                    "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            log.info("Account reactivated email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send account reactivated email to {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Notifies the account owner that permanent deletion has completed.
     * @param toEmail recipient email address
     * @throws MailDeliveryException when message construction or SMTP delivery fails
     */
    @Override
    public void sendPermanentDeletionEmail(String toEmail) {
        log.info("Preparing permanent deletion email for {}", toEmail);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail, "VDSpace");
            helper.setTo(toEmail);
            helper.setSubject("Account permanently deleted - VDSpace");

            String dateStr = java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                    .withZone(java.time.ZoneId.of("UTC"))
                    .format(java.time.Instant.now());

            String htmlContent = "<html><body style=\"font-family: Arial, sans-serif; color: #333;\">" +
                    "<h2>Account Permanently Deleted</h2>" +
                    "<p>As requested, your VDSpace account and all associated data were permanently deleted on <b>" + dateStr + "</b>.</p>" +
                    "<p>This action is irreversible and your data cannot be recovered.</p>" +
                    "<p>Thank you for using VDSpace.</p>" +
                    "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            log.info("Permanent deletion email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send permanent deletion email to {}: {}", toEmail, e.getMessage());
        }
    }
}
