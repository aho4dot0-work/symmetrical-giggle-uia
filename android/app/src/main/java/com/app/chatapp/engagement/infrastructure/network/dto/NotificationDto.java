package com.app.chatapp.engagement.infrastructure.network.dto;

import java.util.Map;

public class NotificationDto {
    private String id;
    private String type;
    private String title;
    private String description;
    private String icon;
    private String createdAt;
    private boolean read;
    private Map<String, String> metadata;

    public String getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public String getCreatedAt() { return createdAt; }
    public boolean isRead() { return read; }
    public Map<String, String> getMetadata() { return metadata; }
}
