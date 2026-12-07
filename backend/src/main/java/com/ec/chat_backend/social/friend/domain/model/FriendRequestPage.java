package com.ec.chat_backend.social.friend.domain.model;

import java.util.List;

/**
 * Page of friend-request domain objects and the pagination metadata used by query services.
 */
public class FriendRequestPage {
    /** Requests contained in this page. */
    private List<FriendRequest> items;
    /** Total number of matching requests across all pages. */
    private long totalElements;
    /** Zero-based index of this page. */
    private int page;
    /** Requested page capacity. */
    private int size;

    /** Creates an empty instance for persistence mapping and serialization frameworks. */
    public FriendRequestPage() {}

    /**
     * Creates a page with its result items and pagination metadata.
     * @param items requests in this page
     * @param totalElements total matching request count
     * @param page zero-based page index
     * @param size requested page capacity
     */
    public FriendRequestPage(List<FriendRequest> items, long totalElements, int page, int size) {
        this.items = items;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
    }

/** @return requests contained in this page */
    public List<FriendRequest> getItems() { return items; }
/** @param items requests to store in this page */
    public void setItems(List<FriendRequest> items) { this.items = items; }
/** @return total matching request count across all pages */
    public long getTotalElements() { return totalElements; }
/** @param totalElements total matching request count */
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
