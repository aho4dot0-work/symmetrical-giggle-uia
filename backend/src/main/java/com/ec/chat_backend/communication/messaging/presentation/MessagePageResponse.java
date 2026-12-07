package com.ec.chat_backend.communication.messaging.presentation;

import java.util.List;

public class MessagePageResponse {
    private List<MessageDto> items;
    private int page;
    private int size;
    private long totalElements;
    private boolean hasMore;

    public MessagePageResponse() {}

    public MessagePageResponse(List<MessageDto> items, int page, int size, long totalElements, boolean hasMore) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.hasMore = hasMore;
    }

    public List<MessageDto> getItems() { return items; }
    public void setItems(List<MessageDto> items) { this.items = items; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }

    public boolean isHasMore() { return hasMore; }
    public void setHasMore(boolean hasMore) { this.hasMore = hasMore; }
}
