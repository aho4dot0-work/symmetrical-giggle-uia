package com.ec.chat_backend.social.friend.presentation;

import java.time.Instant;

public class FriendRequestDto {
    private String id;
    private String senderId;
    private String receiverId;
    private String status;
    private String message;
    private Instant createdAt;
    private String senderEmail;
    private String senderDisplayName;
    private String senderProfessionalStatus;
    private String senderAvatarUrl;
    private String receiverEmail;
    private String receiverDisplayName;
    private String receiverProfessionalStatus;
    private String receiverAvatarUrl;

    public FriendRequestDto() {}

    public FriendRequestDto(String id, String senderId, String receiverId, String status, String message, Instant createdAt, 
                            String senderEmail, String senderDisplayName, String senderProfessionalStatus, String senderAvatarUrl,
                            String receiverEmail, String receiverDisplayName, String receiverProfessionalStatus, String receiverAvatarUrl) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = status;
        this.message = message;
        this.createdAt = createdAt;
        this.senderEmail = senderEmail;
        this.senderDisplayName = senderDisplayName;
        this.senderProfessionalStatus = senderProfessionalStatus;
        this.senderAvatarUrl = senderAvatarUrl;
        this.receiverEmail = receiverEmail;
        this.receiverDisplayName = receiverDisplayName;
        this.receiverProfessionalStatus = receiverProfessionalStatus;
        this.receiverAvatarUrl = receiverAvatarUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }
    public String getSenderDisplayName() { return senderDisplayName; }
    public void setSenderDisplayName(String senderDisplayName) { this.senderDisplayName = senderDisplayName; }
    public String getSenderProfessionalStatus() { return senderProfessionalStatus; }
    public void setSenderProfessionalStatus(String senderProfessionalStatus) { this.senderProfessionalStatus = senderProfessionalStatus; }
    public String getSenderAvatarUrl() { return senderAvatarUrl; }
    public void setSenderAvatarUrl(String senderAvatarUrl) { this.senderAvatarUrl = senderAvatarUrl; }

    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }
    public String getReceiverDisplayName() { return receiverDisplayName; }
    public void setReceiverDisplayName(String receiverDisplayName) { this.receiverDisplayName = receiverDisplayName; }
    public String getReceiverProfessionalStatus() { return receiverProfessionalStatus; }
    public void setReceiverProfessionalStatus(String receiverProfessionalStatus) { this.receiverProfessionalStatus = receiverProfessionalStatus; }
    public String getReceiverAvatarUrl() { return receiverAvatarUrl; }
    public void setReceiverAvatarUrl(String receiverAvatarUrl) { this.receiverAvatarUrl = receiverAvatarUrl; }
}
