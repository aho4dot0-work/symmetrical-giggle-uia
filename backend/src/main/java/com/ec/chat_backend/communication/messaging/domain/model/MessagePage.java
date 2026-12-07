package com.ec.chat_backend.communication.messaging.domain.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MessagePage {
    private List<Message> items;
    private long totalElements;
    private int page;
    private int size;
    private boolean hasMore;
}
