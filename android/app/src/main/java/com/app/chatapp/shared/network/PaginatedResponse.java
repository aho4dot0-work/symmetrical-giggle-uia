package com.app.chatapp.shared.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PaginatedResponse<T> {
    @SerializedName("items")
    private List<T> items;
    @SerializedName("page")
    private int page;
    @SerializedName("size")
    private int size;
    @SerializedName("totalElements")
    private long totalElements;

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
}
