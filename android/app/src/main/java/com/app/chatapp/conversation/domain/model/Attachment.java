package com.app.chatapp.conversation.domain.model;

import java.io.Serializable;

public class Attachment implements Serializable {
    public enum Type {
        MEDIA, FILE, GIF, STICKER
    }

    private String id;
    private Type type;
    private String mediaType;
    private String url;
    private String thumbnailUrl;
    private String fileName;
    private long fileSize;

    public Attachment(String id, Type type, String mediaType, String url, String thumbnailUrl, String fileName, long fileSize) {
        this.id = id;
        this.type = type;
        this.mediaType = mediaType;
        this.url = url;
        this.thumbnailUrl = thumbnailUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }

    public String getId() { return id; }
    public Type getType() { return type; }
    public String getMediaType() { return mediaType; }
    public String getUrl() { return url; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public String getFileName() { return fileName; }
    public long getFileSize() { return fileSize; }
}
