package com.ec.chat_backend.communication.conversation.domain.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Page of conversations returned by a domain repository query.
 */
@Getter
@Setter
@AllArgsConstructor
public class ConversationPage {
    /** Conversations contained in this page. */
    private List<Conversation> items;
    /** Total number of matching conversations across all pages. */
    private long totalElements;
    /** Zero-based page index represented by this result. */
    private int page;
    /** Requested maximum number of elements per page. */
    private int size;
}
