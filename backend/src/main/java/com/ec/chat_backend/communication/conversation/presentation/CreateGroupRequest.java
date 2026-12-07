package com.ec.chat_backend.communication.conversation.presentation;

import java.util.List;

/**
 * Request payload for creating a group conversation.
 */
public class CreateGroupRequest {
    /** Display name assigned to the group. */
    private String name;
    /** Optional group description. */
    private String description;
    /** Optional group avatar URL. */
    private String avatarUrl;
    /** Account identifiers to add as initial group members. */
    private List<String> memberIds;

    /** Creates an empty request for JSON deserialization. */
    public CreateGroupRequest() {}

    /**
     * Creates a group request with metadata and initial members.
     * @param name group display name
     * @param description optional group description
     * @param avatarUrl optional avatar URL
     * @param memberIds initial member account identifiers
     */
    public CreateGroupRequest(String name, String description, String avatarUrl, List<String> memberIds) {
        this.name = name;
        this.description = description;
        this.avatarUrl = avatarUrl;
        this.memberIds = memberIds;
    }

    /** @return group display name */
    public String getName() { return name; }
    /** @param name group display name */
    public void setName(String name) { this.name = name; }

    /** @return optional group description */
    public String getDescription() { return description; }
    /** @param description optional group description */
    public void setDescription(String description) { this.description = description; }

    /** @return optional avatar URL */
    public String getAvatarUrl() { return avatarUrl; }
    /** @param avatarUrl optional avatar URL */
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    /** @return initial member account identifiers */
    public List<String> getMemberIds() { return memberIds; }
    /** @param memberIds initial member account identifiers */
    public void setMemberIds(List<String> memberIds) { this.memberIds = memberIds; }
}
