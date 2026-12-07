package com.ec.chat_backend.communication.messaging.presentation;

import java.util.List;

/**
 * API response wrapper for a page of message DTOs and pagination metadata.
 */
public class MessagePageResponse {
    /** Message items contained in the current page. */
    private List<MessageDto> items;
    /** Zero-based page index. */
    private int page;
    /** Requested maximum number of messages per page. */
    private int size;
    /** Total number of matching messages across all pages. */
    private long totalElements;
    /** Whether another page of messages is available. */
    private boolean hasMore;

    /** Creates an empty response for serialization frameworks. */
    public MessagePageResponse() {}

    /**
     * Creates a page response with message items and pagination metadata.
     * @param items message DTOs in the page
     * @param page zero-based page index
     * @param size requested page size
     * @param totalElements total number of matching messages
     * @param hasMore whether additional messages are available
     */
    public MessagePageResponse(List<MessageDto> items, int page, int size, long totalElements, boolean hasMore) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.hasMore = hasMore;
    }

    /** @return message items */
    public List<MessageDto> getItems() { return items; }
    /** @param items message items */
    public void setItems(List<MessageDto> items) { this.items = items; }

    /** @return zero-based page index */
    public int getPage() { return page; }
    /** @param page zero-based page index */
    public void setPage(int page) { this.page = page; }

    /** @return requested page size */
    public int getSize() { return size; }
    /** @param size requested page size */
    public void setSize(int size) { this.size = size; }

    /** @return total matching message count */
    public long getTotalElements() { return totalElements; }
    /** @param totalElements total matching message count */
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }

    /** @return whether another page is available */
    public boolean isHasMore() { return hasMore; }
    /** @param hasMore whether another page is available */
    public void setHasMore(boolean hasMore) { this.hasMore = hasMore; }
}
