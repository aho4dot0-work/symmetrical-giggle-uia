package com.ec.chat_backend.social.friend.domain.model;

import java.util.List;

/**
 * Page of friendship domain objects and the pagination metadata used by connection queries.
 */
public class FriendshipPage {
    /** Friendships contained in this page. */
    private List<Friendship> items;
    /** Total number of matching friendships across all pages. */
    private long totalElements;
    /** Zero-based index of this page. */
    private int page;
    /** Requested page capacity. */
    private int size;

    /** Creates an empty instance for persistence mapping and serialization frameworks. */
    public FriendshipPage() {}

    /**
     * Creates a page with friendship results and pagination metadata.
     * @param items friendships contained in the page
     * @param totalElements total matching friendship count
     * @param page zero-based page index
     * @param size requested page capacity
     */
    public FriendshipPage(List<Friendship> items, long totalElements, int page, int size) {
        this.items = items;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
    }

/** @return friendships contained in this page */
    public List<Friendship> getItems() { return items; }
/** @param items friendships to store in this page */
    public void setItems(List<Friendship> items) { this.items = items; }
/** @return total matching friendship count across all pages */
    public long getTotalElements() { return totalElements; }
/** @param totalElements total matching friendship count */
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
/** @return zero-based page index */
    public int getPage() { return page; }
/** @param page zero-based page index to assign */
    public void setPage(int page) { this.page = page; }
/** @return requested page capacity */
    public int getSize() { return size; }
/** @param size requested page capacity to assign */
    public void setSize(int size) { this.size = size; }
}
