package com.ec.chat_backend.identity.user.domain.exception;

import com.ec.chat_backend.identity.user.domain.model.UserStatus;
import lombok.Getter;
import java.time.Instant;

/**
 * Indicates that an account lifecycle state prevents the requested operation.
 *
 * <p>The exception carries the current status and optional scheduled-deletion metadata
 * so the API layer can return an actionable account-state response.
 */
@Getter
public class AccountStatusException extends RuntimeException {
    /** Current lifecycle status of the account. */
    private final UserStatus status;
    /** Canonical account email associated with the lifecycle restriction. */
    private final String email;
    /** Scheduled permanent-deletion timestamp, when applicable. */
    private final Instant scheduledDeletionAt;

    /**
     * Creates an account-status exception without a scheduled-deletion timestamp.
     * @param message client-facing explanation of the lifecycle restriction
     * @param status current account lifecycle status
     * @param email canonical account email
     */
    public AccountStatusException(String message, UserStatus status, String email) {
        this(message, status, email, null);
    }

    /**
     * Creates an account-status exception with optional deletion scheduling metadata.
     * @param message client-facing explanation of the lifecycle restriction
     * @param status current account lifecycle status
     * @param email canonical account email
     * @param scheduledDeletionAt scheduled deletion time, when applicable
     */
    public AccountStatusException(String message, UserStatus status, String email, Instant scheduledDeletionAt) {
        super(message);
        this.status = status;
        this.email = email;
        this.scheduledDeletionAt = scheduledDeletionAt;
    }
}
