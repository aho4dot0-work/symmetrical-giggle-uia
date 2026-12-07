package com.ec.chat_backend.communication.conversation.presentation;

import java.util.List;

public class CreateGroupRequest {
    private String name;
    private String description;
    private String avatarUrl;
    private List<String> memberIds;

    public CreateGroupRequest() {}

    public CreateGroupRequest(String name, String description, String avatarUrl, List<String> memberIds) {
        this.name = name;
        this.description = description;
        this.avatarUrl = avatarUrl;
        this.memberIds = memberIds;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public List<String> getMemberIds() { return memberIds; }
    public void setMemberIds(List<String> memberIds) { this.memberIds = memberIds; }
}
