package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.Date;

public class FriendRequestDto {
    @SerializedName("id")
    public String id;
    @SerializedName("senderId")
    public String senderId;
    @SerializedName("receiverId")
    public String receiverId;
    @SerializedName("status")
    public String status;
    @SerializedName("message")
    public String message;
    @SerializedName("createdAt")
    public Date createdAt;
    @SerializedName("senderEmail")
    public String senderEmail;
    @SerializedName("senderDisplayName")
    public String senderDisplayName;
    @SerializedName("senderProfessionalStatus")
    public String senderProfessionalStatus;
    @SerializedName("senderAvatarUrl")
    public String senderAvatarUrl;

    @SerializedName("receiverDisplayName")
    public String receiverDisplayName;
    @SerializedName("receiverProfessionalStatus")
    public String receiverProfessionalStatus;
    @SerializedName("receiverAvatarUrl")
    public String receiverAvatarUrl;
}
