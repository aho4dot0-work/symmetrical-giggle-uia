package com.ec.chat_backend.social.friend.presentation;

import java.util.List;

public class FriendRequestsPageResponse {
    private List<FriendRequestDto> items;
    private int page;
    private int size;
    private long totalElements;

    public FriendRequestsPageResponse() {}

    public FriendRequestsPageResponse(List<FriendRequestDto> items, int page, int size, long totalElements) {
        this.items = items; this.page = page; this.size = size; this.totalElements = totalElements;
    }

    public List<FriendRequestDto> getItems() { return items; }
    public void setItems(List<FriendRequestDto> items) { this.items = items; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
}
