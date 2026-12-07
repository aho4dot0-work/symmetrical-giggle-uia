package com.ec.chat_backend.social.friend.domain.model;

import java.util.List;

public class FriendshipPage {
    private List<Friendship> items;
    private long totalElements;
    private int page;
    private int size;

    public FriendshipPage() {}

    public FriendshipPage(List<Friendship> items, long totalElements, int page, int size) {
        this.items = items;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
    }

    public List<Friendship> getItems() { return items; }
    public void setItems(List<Friendship> items) { this.items = items; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
}
