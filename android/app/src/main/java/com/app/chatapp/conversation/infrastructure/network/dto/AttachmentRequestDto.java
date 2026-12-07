package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class AttachmentRequestDto {
    @SerializedName("id")
    private String id;
    @SerializedName("type")
    private String type;
    @SerializedName("mediaType")
    private String mediaType;
    @SerializedName("url")
    private String url;
    @SerializedName("thumbnailUrl")
    private String thumbnailUrl;
    @SerializedName("fileName")
    private String fileName;
    @SerializedName("fileSize")
    private long fileSize;

    public AttachmentRequestDto(String id, String type, String mediaType, String url, String thumbnailUrl, String fileName, long fileSize) {
        this.id = id;
        this.type = type;
        this.mediaType = mediaType;
        this.url = url;
        this.thumbnailUrl = thumbnailUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }
}
