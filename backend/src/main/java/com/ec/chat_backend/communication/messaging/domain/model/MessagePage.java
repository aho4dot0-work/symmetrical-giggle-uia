package com.ec.chat_backend.communication.messaging.domain.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Page of messages returned for a conversation history query.
 */
@Getter
@Setter
@AllArgsConstructor
public class MessagePage {
    /** Messages contained in this page. */
    private List<Message> items;
    /** Total number of matching messages across all pages. */
    private long totalElements;
    /** Zero-based page index represented by this result. */
    private int page;
    /** Requested maximum number of messages per page. */
    private int size;
    /** Whether additional messages are available beyond this page. */
    private boolean hasMore;
}
