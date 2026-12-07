package com.ec.chat_backend.communication.conversation.domain.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ConversationPage {
    private List<Conversation> items;
    private long totalElements;
    private int page;
    private int size;
}
