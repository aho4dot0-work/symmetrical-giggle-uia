package com.ec.chat_backend.communication.conversation.infrastructure.persistence;

import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code conversations} table.
 */
@Entity
@Table(name = "conversations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConversationEntity {
    /** Primary key of the conversation. */
    @Id
    private String id;

    /** Conversation category persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "conversation_type", nullable = false)
    private ConversationType conversationType;

    /** Optional display name for the conversation. */
    @Column(name = "name", length = 255)
    private String name;

    /** Optional long-form conversation description. */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** Optional conversation avatar URL. */
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    /** Optional conversation wallpaper URL. */
    @Column(name = "wallpaper_url", length = 500)
    private String wallpaperUrl;

    /** Identifier of the account that created the conversation. */
    @Column(name = "created_by_id", nullable = false, length = 32)
    private String createdById;

    /** Timestamp at which the conversation was created. */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    /** Timestamp of the most recent tracked conversation update. */
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant updatedAt;
}
