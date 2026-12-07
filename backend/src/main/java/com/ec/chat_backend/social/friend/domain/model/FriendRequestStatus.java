package com.ec.chat_backend.social.friend.domain.model;

/**
 * Lifecycle states for a connection request.
 * These names are persisted and exposed through request status representations; treat them as stable values.
 */
public enum FriendRequestStatus {
    /** Request has been created and awaits a receiver decision. */
    PENDING,
    /** Receiver accepted the request and the connection can be established. */
    ACCEPTED,
    /** Receiver declined the request. */
    REJECTED,
    /** Sender withdrew the request before it was accepted. */
    CANCELLED,
    /** Request passed its validity period without being accepted. */
    EXPIRED
}
