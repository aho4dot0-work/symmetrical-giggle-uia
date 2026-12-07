package com.ec.chat_backend.identity.user.domain.model;

import java.util.List;

/**
 * Page of user sessions returned by a paginated session-management query.
 */
public class UserSessionPage {
    /** Sessions contained in the current page. */
    private List<UserSession> items;
    /** Total number of matching sessions across all pages. */
    private long totalElements;
    /** Zero-based page index. */
    private int page;
    /** Requested maximum number of sessions per page. */
    private int size;

    /** Creates an empty page for serialization frameworks. */
    public UserSessionPage() {}

    /**
     * Creates a session page with items and pagination metadata.
     * @param items sessions in the page
     * @param totalElements total number of matching sessions
     * @param page zero-based page index
     * @param size requested page size
     */
    public UserSessionPage(List<UserSession> items, long totalElements, int page, int size) {
        this.items = items;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
    }

    /** @return session items */
    public List<UserSession> getItems() {
        return items;
    }

    /** @param items session items */
    public void setItems(List<UserSession> items) {
        this.items = items;
    }

    /** @return total matching session count */
    public long getTotalElements() {
        return totalElements;
    }

    /** @param totalElements total matching session count */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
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
}
