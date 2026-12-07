package com.ec.chat_backend.social.friend.presentation;

public class RelationshipStatusResponse {
    private boolean isFriend;
    private String requestStatus;
    private String requestId;

    public RelationshipStatusResponse() {}

    public RelationshipStatusResponse(boolean isFriend, String requestStatus, String requestId) {
        this.isFriend = isFriend;
        this.requestStatus = requestStatus;
        this.requestId = requestId;
    }

    public boolean isIsFriend() { return isFriend; }
    public void setIsFriend(boolean friend) { isFriend = friend; }
    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) { this.requestStatus = requestStatus; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
}
