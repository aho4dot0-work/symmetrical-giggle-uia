package com.ec.chat_backend.identity.user.presentation;

import java.util.List;

/**
 * API response wrapper for a page of user sessions.
 */
public class SessionPageResponse {

    /** Session DTOs contained in the current page. */
    private List<SessionDto> items;
    /** Zero-based page index. */
    private int page;
    /** Requested maximum number of sessions per page. */
    private int size;
    /** Total number of matching sessions across all pages. */
    private long totalElements;

    /** Creates an empty response for serialization frameworks. */
    public SessionPageResponse() {}

    /**
     * Creates a session page response with pagination metadata.
     * @param items sessions contained in the page
     * @param page zero-based page index
     * @param size requested page size
     * @param totalElements total number of matching sessions
     */
    public SessionPageResponse(List<SessionDto> items, int page, int size, long totalElements) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
    }

    /** @return session items */
    public List<SessionDto> getItems() {
        return items;
    }

    /** @param items session items */
    public void setItems(List<SessionDto> items) {
        this.items = items;
    }

    /** @return zero-based page index */
    public int getPage() {
        return page;
    }

    /** @param page zero-based page index */
    public void setPage(int page) {
        this.page = page;
    }

    /** @return requested page size */
    public int getSize() {
        return size;
    }

    /** @param size requested page size */
    public void setSize(int size) {
        this.size = size;
    }

    /** @return total matching session count */
    public long getTotalElements() {
        return totalElements;
    }

    /** @param totalElements total matching session count */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }
}
