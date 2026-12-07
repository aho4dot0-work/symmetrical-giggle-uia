package com.ec.chat_backend.communication.conversation.presentation;

import java.util.List;

/**
 * API response wrapper for a page of conversation DTOs.
 */
public class ConversationPageResponse {
    /** Conversation items in the current page. */
    private List<ConversationDto> items;
    /** Zero-based page index. */
    private int page;
    /** Requested maximum number of items per page. */
    private int size;
    /** Total number of matching conversations across all pages. */
    private long totalElements;

    /** Creates an empty response for serialization frameworks. */
    public ConversationPageResponse() {}

    /**
     * Creates a page response with items and pagination metadata.
     * @param items conversation DTOs in the page
     * @param page zero-based page index
     * @param size requested page size
     * @param totalElements total number of matching conversations
     */
    public ConversationPageResponse(List<ConversationDto> items, int page, int size, long totalElements) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
    }

    /** @return conversation items */
    public List<ConversationDto> getItems() { return items; }
    /** @param items conversation items */
    public void setItems(List<ConversationDto> items) { this.items = items; }

    /** @return zero-based page index */
    public int getPage() { return page; }
    /** @param page zero-based page index */
    public void setPage(int page) { this.page = page; }

    /** @return requested page size */
    public int getSize() { return size; }
    /** @param size requested page size */
    public void setSize(int size) { this.size = size; }

    /** @return total matching conversation count */
    public long getTotalElements() { return totalElements; }
    /** @param totalElements total matching conversation count */
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
}
