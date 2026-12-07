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
     * Supplies a sender that deliberately discards email messages in test contexts.
     *
     * @return no-op email sender used by integration tests
     */
    @Bean
    @Primary
    EmailSender testEmailSender() {
        return new EmailSender() {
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
                // Email delivery is not part of these HTTP and persistence integration tests.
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
        };
    }
}
