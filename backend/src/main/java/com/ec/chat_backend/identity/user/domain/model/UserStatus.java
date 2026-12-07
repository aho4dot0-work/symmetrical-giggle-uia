package com.ec.chat_backend.identity.user.domain.model;

/** Defines the lifecycle states an account can occupy. */
public enum UserStatus {
    /** Account is active and available for normal use. */
    ACTIVE,
    /** Account has been inactivated but not permanently deleted. */
    INACTIVE,
    /** Permanent deletion has been scheduled for a future time. */
    DELETION_SCHEDULED,
    /** Account deletion has completed. */
    DELETED
}
