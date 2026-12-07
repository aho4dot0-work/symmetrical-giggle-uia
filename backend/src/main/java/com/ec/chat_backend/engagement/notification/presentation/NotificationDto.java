package com.ec.chat_backend.engagement.notification.presentation;

import lombok.Builder;
import lombok.Getter;
import java.util.Map;

@Getter
@Builder
public class NotificationDto {
    private String id;
    private String type;
    private String title;
    private String description;
    private String icon;
    private String createdAt;
    private boolean read;
    private Map<String, String> metadata;
}
