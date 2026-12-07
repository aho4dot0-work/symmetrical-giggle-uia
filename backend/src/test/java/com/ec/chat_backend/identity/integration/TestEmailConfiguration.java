package com.ec.chat_backend.identity.integration;

import com.ec.chat_backend.identity.user.application.service.EmailSender;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Replaces external SMTP delivery with a deterministic in-process sender for integration tests.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestEmailConfiguration {

    /**
     * Supplies a sender that discards delivery while retaining reset OTPs for assertions.
     *
     * @return test email sender used by integration tests
     */
    @Bean
    @Primary
    TestEmailSender testEmailSender() {
        return new TestEmailSender();
    }

    /**
     * Test-only email sender that captures the password-reset OTP without writing secrets to logs.
     */
    public static class TestEmailSender implements EmailSender {

        private volatile String lastPasswordResetOtp;

        /**
         * Returns the OTP from the most recent password-reset email request.
         *
         * @return most recently generated OTP, or null before one has been sent
         */
        public String getLastPasswordResetOtp() {
            return lastPasswordResetOtp;
        }

        @Override
        public void sendVerificationEmail(String toEmail, String verificationToken) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }

        @Override
        public void sendReactivationEmail(String toEmail, String verificationToken) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }

        @Override
        public void sendPasswordResetEmail(String toEmail, String resetToken) {
            lastPasswordResetOtp = resetToken;
        }

        @Override
        public void sendDeletionScheduledEmail(String toEmail, java.time.Instant scheduledAt) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }

        @Override
        public void sendDeletionCancelledEmail(String toEmail) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }

        @Override
        public void sendAccountInactivatedEmail(String toEmail) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }

        @Override
        public void sendAccountReactivatedEmail(String toEmail) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }

        @Override
        public void sendPermanentDeletionEmail(String toEmail) {
            // Email delivery is not part of these HTTP and persistence integration tests.
        }
    }
}
