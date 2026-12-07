package com.ec.chat_backend.identity.user.domain.exception;

import com.ec.chat_backend.identity.user.domain.model.UserStatus;
import lombok.Getter;
import java.time.Instant;

@Getter
public class AccountStatusException extends RuntimeException {
    private final UserStatus status;
    private final String email;
    private final Instant scheduledDeletionAt;

    public AccountStatusException(String message, UserStatus status, String email) {
        this(message, status, email, null);
    }

    public AccountStatusException(String message, UserStatus status, String email, Instant scheduledDeletionAt) {
        super(message);
        this.status = status;
        this.email = email;
        this.scheduledDeletionAt = scheduledDeletionAt;
    }
}
