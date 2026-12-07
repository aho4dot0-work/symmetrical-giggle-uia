package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class AttachmentResponseDto {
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

    public String getId() { return id; }
    public String getType() { return type; }
    public String getMediaType() { return mediaType; }
    public String getUrl() { return url; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public String getFileName() { return fileName; }
    public long getFileSize() { return fileSize; }
}
