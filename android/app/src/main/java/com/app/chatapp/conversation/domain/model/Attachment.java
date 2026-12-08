package com.app.chatapp.conversation.domain.model;

import java.io.Serializable;

/**
 * Represents attachment data used by the conversation feature.
 */
public class Attachment implements Serializable {
    /**
     * Defines the supported attachment categories.
     */
    public enum Type {
        MEDIA, FILE, GIF, STICKER
    }

    /**
     * stable identifier.
     */
    private String id;
    /**
     * attachment or conversation category.
     */
    private Type type;
    /**
     * MIME media type.
     */
    private String mediaType;
    /**
     * resource URL.
     */
    private String url;
    /**
     * preview image URL.
     */
    private String thumbnailUrl;
    /**
     * original display file name.
     */
    private String fileName;
    /**
     * resource size in bytes.
     */
    private long fileSize;

    /**
     * Creates a attachment model using the supplied values.
     *
     * @param id stable model identifier
     *
     * @param type model category
     *
     * @param mediaType MIME media type
     *
     * @param url resource URL
     *
     * @param thumbnailUrl thumbnail URL
     *
     * @param fileName display file name
     *
     * @param fileSize resource size in bytes
     */
    public Attachment(String id, Type type, String mediaType, String url, String thumbnailUrl, String fileName, long fileSize) {
        this.id = id;
        this.type = type;
        this.mediaType = mediaType;
        this.url = url;
        this.thumbnailUrl = thumbnailUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }

    /**
     * Returns stable identifier.
     *
     * @return stable identifier.
     */
    public String getId() { return id; }
    /**
     * Returns attachment or conversation category.
     *
     * @return attachment or conversation category.
     */
    public Type getType() { return type; }
    /**
     * Returns MIME media type.
     *
     * @return MIME media type.
     */
    public String getMediaType() { return mediaType; }
    /**
     * Returns resource URL.
     *
     * @return resource URL.
     */
    public String getUrl() { return url; }
    /**
     * Returns preview image URL.
     *
     * @return preview image URL.
     */
    public String getThumbnailUrl() { return thumbnailUrl; }
    /**
     * Returns original display file name.
     *
     * @return original display file name.
     */
    public String getFileName() { return fileName; }
    /**
     * Returns resource size in bytes.
     *
     * @return resource size in bytes.
     */
    public long getFileSize() { return fileSize; }
}
