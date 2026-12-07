package com.ec.chat_backend.social.friend.presentation;

public class BlockRequest {
    private String blockedId;
    private String reason;

    public BlockRequest() {}

    public BlockRequest(String blockedId, String reason) {
        this.blockedId = blockedId;
        this.reason = reason;
    }

    public String getBlockedId() { return blockedId; }
    public void setBlockedId(String blockedId) { this.blockedId = blockedId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
