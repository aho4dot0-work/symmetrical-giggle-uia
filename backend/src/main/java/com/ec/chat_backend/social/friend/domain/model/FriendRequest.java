package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;

/**
 * Domain representation of a connection request between two accounts.
 * The sender initiates the request; the receiver is the participant allowed to accept or reject it.
 */
public class FriendRequest {
    /** Stable identifier of this request. */
    private String id;
    /** Account identifier of the participant who initiated the request. */
    private String senderId;
    /** Account identifier of the intended recipient. */
    private String receiverId;
    /** Current lifecycle state of the request. */
    private FriendRequestStatus status;
    /** Optional text supplied by the sender with the request. */
    private String message;
    /** Instant at which the request was created. */
    private Instant createdAt;
    /** Instant of the most recent lifecycle update, or {@code null} before one is recorded. */
    private Instant updatedAt;
    /** Optional expiry instant after which the request should no longer be actionable. */
    private Instant expiresAt;

    /** Creates an empty instance for persistence mapping and serialization frameworks. */
    public FriendRequest() {}

    /**
     * Creates a request with its initial identity, participants, state, message, and creation time.
     * @param id request identifier
     * @param senderId initiating account identifier
     * @param receiverId recipient account identifier
     * @param status initial request state
     * @param message optional message from the sender
     * @param createdAt creation instant
     */
    public FriendRequest(String id, String senderId, String receiverId, FriendRequestStatus status, String message, Instant createdAt) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = status;
        this.message = message;
        this.createdAt = createdAt;
    }

    /** @return the request identifier */
    public String getId() { return id; }
    /** @param id request identifier to assign */
    public void setId(String id) { this.id = id; }
    /** @return the initiating account identifier */
    public String getSenderId() { return senderId; }
    /** @param senderId initiating account identifier to assign */
    public void setSenderId(String senderId) { this.senderId = senderId; }
    /** @return the recipient account identifier */
    public String getReceiverId() { return receiverId; }
    /** @param receiverId recipient account identifier to assign */
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    /** @return the current request lifecycle state */
    public FriendRequestStatus getStatus() { return status; }
    /** @param status lifecycle state to assign */
    public void setStatus(FriendRequestStatus status) { this.status = status; }
    /** @return optional message supplied by the sender */
    public String getMessage() { return message; }
    /** @param message optional sender message to assign */
    public void setMessage(String message) { this.message = message; }
    /** @return creation instant */
    public Instant getCreatedAt() { return createdAt; }
    /** @param createdAt creation instant to assign */
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    /** @return last lifecycle-update instant, or {@code null} if not recorded */
    public Instant getUpdatedAt() { return updatedAt; }
    /** @param updatedAt last lifecycle-update instant to assign */
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    /** @return expiry instant, or {@code null} when no expiry is assigned */
    public Instant getExpiresAt() { return expiresAt; }
    /** @param expiresAt expiry instant to assign, or {@code null} for no expiry */
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}
