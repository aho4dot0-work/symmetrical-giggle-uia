package com.app.chatapp.relationship.domain.model;

import java.io.Serializable;
import java.util.Date;

public class FriendRequest implements Serializable {
    private final String id;
    private final String senderId;
    private final String senderDisplayName;
    private final String message;
    private final Date createdAt;
    private final String professionalStatus;
    private final String avatarUrl;
    private final String receiverId;
    private final String receiverDisplayName;
    private final String receiverProfessionalStatus;
    private final String receiverAvatarUrl;

    public FriendRequest(String id, String senderId, String senderDisplayName, String message, Date createdAt, String professionalStatus, String avatarUrl,
                         String receiverId, String receiverDisplayName, String receiverProfessionalStatus, String receiverAvatarUrl) {
        this.id = id;
        this.senderId = senderId;
        this.senderDisplayName = senderDisplayName;
        this.message = message;
        this.createdAt = createdAt;
        this.professionalStatus = professionalStatus;
        this.avatarUrl = avatarUrl;
        this.receiverId = receiverId;
        this.receiverDisplayName = receiverDisplayName;
        this.receiverProfessionalStatus = receiverProfessionalStatus;
        this.receiverAvatarUrl = receiverAvatarUrl;
    }

    public String getId() { return id; }
    public String getSenderId() { return senderId; }
    public String getSenderDisplayName() { return senderDisplayName; }
    public String getMessage() { return message; }
    public Date getCreatedAt() { return createdAt; }
    public String getProfessionalStatus() { return professionalStatus; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getReceiverId() { return receiverId; }
    public String getReceiverDisplayName() { return receiverDisplayName; }
    public String getReceiverProfessionalStatus() { return receiverProfessionalStatus; }
    public String getReceiverAvatarUrl() { return receiverAvatarUrl; }
}
