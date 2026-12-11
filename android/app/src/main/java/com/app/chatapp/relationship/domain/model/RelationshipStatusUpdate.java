package com.app.chatapp.relationship.domain.model;

/** Relationship state from the authenticated account's perspective. */
public class RelationshipStatusUpdate {
    private final String userId;
    private final String status;
    private final String requestId;
    private final boolean friend;
    private final Boolean blockedByCurrentUser;
    private final Boolean blockedByOtherUser;
    private final Boolean mutedByCurrentUser;
    private final String mutedUntil;

    public RelationshipStatusUpdate(String userId, String status, boolean friend) {
        this(userId, status, null, friend);
    }

    public RelationshipStatusUpdate(String userId, String status, String requestId, boolean friend) {
        this(userId, status, requestId, friend, null, null, null, null);
    }

    public RelationshipStatusUpdate(
            String userId,
            String status,
            String requestId,
            boolean friend,
            Boolean blockedByCurrentUser,
            Boolean blockedByOtherUser,
            Boolean mutedByCurrentUser,
            String mutedUntil) {
        this.userId = userId;
        this.status = status;
        this.requestId = requestId;
        this.friend = friend;
        this.blockedByCurrentUser = blockedByCurrentUser;
        this.blockedByOtherUser = blockedByOtherUser;
        this.mutedByCurrentUser = mutedByCurrentUser;
        this.mutedUntil = mutedUntil;
    }

    public String getUserId() { return userId; }
    public String getStatus() { return status; }
    public String getRequestId() { return requestId; }
    public boolean isFriend() { return friend; }
    public Boolean getBlockedByCurrentUser() { return blockedByCurrentUser; }
    public Boolean getBlockedByOtherUser() { return blockedByOtherUser; }
    public Boolean getMutedByCurrentUser() { return mutedByCurrentUser; }
    public String getMutedUntil() { return mutedUntil; }
}
