package com.ec.chat_backend.communication.messaging.domain.model;

/** Defines the supported categories of message attachments. */
public enum AttachmentType {
    /** Photo, audio, video, or other media attachment. */
    MEDIA,
    /** General file attachment. */
    FILE,
    /** Animated GIF attachment. */
    GIF,
    /** Sticker asset attached to a message. */
    STICKER
}
