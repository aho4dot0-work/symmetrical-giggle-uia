package com.ec.chat_backend.social.friend.presentation;

import java.time.Instant;

/** API representation of the relationship between the authenticated account and another user. */
public class RelationshipStatusResponse {
    private boolean isFriend;
    private String requestStatus;
    private String requestId;
    private boolean blockedByCurrentUser;
    private boolean blockedByOtherUser;
    private boolean mutedByCurrentUser;
    private Instant mutedUntil;

    public RelationshipStatusResponse() {
    }

    public RelationshipStatusResponse(boolean isFriend, String requestStatus, String requestId) {
        this(isFriend, requestStatus, requestId, false, false, false, null);
    }

    public RelationshipStatusResponse(
            boolean isFriend,
            String requestStatus,
            String requestId,
            boolean blockedByCurrentUser,
            boolean blockedByOtherUser,
            boolean mutedByCurrentUser,
            Instant mutedUntil) {
        this.isFriend = isFriend;
        this.requestStatus = requestStatus;
        this.requestId = requestId;
        this.blockedByCurrentUser = blockedByCurrentUser;
        this.blockedByOtherUser = blockedByOtherUser;
        this.mutedByCurrentUser = mutedByCurrentUser;
        this.mutedUntil = mutedUntil;
    }

    public boolean isIsFriend() { return isFriend; }
    public void setIsFriend(boolean friend) { isFriend = friend; }
    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) { this.requestStatus = requestStatus; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public boolean isBlockedByCurrentUser() { return blockedByCurrentUser; }
    public void setBlockedByCurrentUser(boolean blockedByCurrentUser) {
        this.blockedByCurrentUser = blockedByCurrentUser;
    }
    public boolean isBlockedByOtherUser() { return blockedByOtherUser; }
    public void setBlockedByOtherUser(boolean blockedByOtherUser) {
        this.blockedByOtherUser = blockedByOtherUser;
    }
    public boolean isMutedByCurrentUser() { return mutedByCurrentUser; }
    public void setMutedByCurrentUser(boolean mutedByCurrentUser) {
        this.mutedByCurrentUser = mutedByCurrentUser;
    }
    public Instant getMutedUntil() { return mutedUntil; }
    public void setMutedUntil(Instant mutedUntil) { this.mutedUntil = mutedUntil; }
}
