package com.ec.chat_backend.communication.messaging.presentation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentRequest {
    private String id;
    private String type;
    private String mediaType;
    private String url;
    private String thumbnailUrl;
    private String fileName;
    private Long fileSize;
}
