package com.app.chatapp.relationship.domain.model;

public class RelationshipStatusUpdate {
    private final String userId;
    private final String status; // PENDING, ACCEPTED, REJECTED, CANCELLED, NONE (or null)
    private final String requestId;
    private final boolean isFriend;

    public RelationshipStatusUpdate(String userId, String status, boolean isFriend) {
        this(userId, status, null, isFriend);
    }

    public RelationshipStatusUpdate(String userId, String status, String requestId, boolean isFriend) {
        this.userId = userId;
        this.status = status;
        this.requestId = requestId;
        this.isFriend = isFriend;
    }

    public String getUserId() { return userId; }
    public String getStatus() { return status; }
    public String getRequestId() { return requestId; }
    public boolean isFriend() { return isFriend; }
}
