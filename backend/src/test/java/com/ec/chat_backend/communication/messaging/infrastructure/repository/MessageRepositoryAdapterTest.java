package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageRepositoryAdapterTest {

    private MessageJpaRepository messageJpaRepository;
    private MessageRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        messageJpaRepository = mock(MessageJpaRepository.class);
        var reactionRepository = mock(
                com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionRepository.class);
        adapter = new MessageRepositoryAdapter(messageJpaRepository, reactionRepository);
    }

    @Test
    void historyPaginationUsesStableDescendingTimestampAndIdOrder() {
        when(messageJpaRepository.findByConversationIdActive(
                org.mockito.ArgumentMatchers.eq("conversation-1"),
                any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.<MessageEntity>of(),
                        PageRequest.of(0, 20),
                        0));

        adapter.findByConversationId("conversation-1", 0, 20);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(messageJpaRepository).findByConversationIdActive(
                org.mockito.ArgumentMatchers.eq("conversation-1"),
                pageableCaptor.capture());
        assertEquals(
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")),
                pageableCaptor.getValue().getSort());
    }

    @Test
    void incrementalSyncUsesCompositeTimestampAndMessageIdCursor() {
        Instant after = Instant.parse("2026-12-13T10:15:30Z");
        when(messageJpaRepository.findByConversationIdAndCreatedAtAfterOrSameTimestampWithIdAfter(
                "conversation-1", after, "message-10"))
                .thenReturn(List.of());

        adapter.findNewerThan("conversation-1", after, "message-10");

        verify(messageJpaRepository)
                .findByConversationIdAndCreatedAtAfterOrSameTimestampWithIdAfter(
                        "conversation-1", after, "message-10");
    }

    @Test
    void hasMoreIsFalseWhenTheFirstPageExactlyContainsAllMessages() {
        assertFalse(hasMore(50, 0, 50));
    }

    @Test
    void hasMoreIsTrueOnlyWhenAFullOrPartialNextPageExists() {
        assertTrue(hasMore(51, 0, 50));
        assertFalse(hasMore(51, 1, 50));
        assertTrue(hasMore(100, 0, 50));
        assertFalse(hasMore(100, 1, 50));
    }

    private boolean hasMore(long totalElements, int page, int size) {
        when(messageJpaRepository.findByConversationIdActive(
                org.mockito.ArgumentMatchers.eq("conversation-1"),
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.<MessageEntity>of(),
                        PageRequest.of(page, size),
                        totalElements));

        return adapter.findByConversationId("conversation-1", page, size).isHasMore();
    }
}
