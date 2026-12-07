package com.ec.chat_backend.social.friend.domain.model;

import java.util.List;

public class FriendRequestPage {
    private List<FriendRequest> items;
    private long totalElements;
    private int page;
    private int size;

    public FriendRequestPage() {}

    public FriendRequestPage(List<FriendRequest> items, long totalElements, int page, int size) {
        this.items = items;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
    }

    public List<FriendRequest> getItems() { return items; }
    public void setItems(List<FriendRequest> items) { this.items = items; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
}
