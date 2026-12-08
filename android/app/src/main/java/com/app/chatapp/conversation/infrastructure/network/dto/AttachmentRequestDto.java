package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Request representation of a server-issued attachment reference submitted with a message.
 *
 * <p>The {@code id} must be the identifier returned by the authenticated upload endpoint.
 * The backend resolves authoritative attachment metadata from its pending-upload record.
 */
public class AttachmentRequestDto {

    /** Server-issued identifier of the pending attachment. */
    @SerializedName("id")
    private String id;

    /** Attachment category returned by the upload endpoint. */
    @SerializedName("type")
    private String type;

    /** Detected MIME media type returned by the upload endpoint. */
    @SerializedName("mediaType")
    private String mediaType;

    /** Server-generated attachment retrieval URL. */
    @SerializedName("url")
    private String url;

    /** Optional server-generated thumbnail URL. */
    @SerializedName("thumbnailUrl")
    private String thumbnailUrl;

    /** Sanitized display file name returned by the upload endpoint. */
    @SerializedName("fileName")
    private String fileName;

    /** Uploaded file size in bytes. */
    @SerializedName("fileSize")
    private long fileSize;

    /**
     * Creates an attachment request while preserving the server-issued identifier.
     *
     * @param id server-issued pending attachment identifier
     * @param type attachment category
     * @param mediaType detected MIME media type
     * @param url server-generated retrieval URL
     * @param thumbnailUrl optional thumbnail URL
     * @param fileName sanitized display file name
     * @param fileSize uploaded file size in bytes
     */
    public AttachmentRequestDto(
            String id,
            String type,
            String mediaType,
            String url,
            String thumbnailUrl,
            String fileName,
            long fileSize) {
        this.id = id;
        this.type = type;
        this.mediaType = mediaType;
        this.url = url;
        this.thumbnailUrl = thumbnailUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }
}
