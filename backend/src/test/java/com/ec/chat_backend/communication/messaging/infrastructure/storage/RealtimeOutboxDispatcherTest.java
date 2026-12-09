package com.ec.chat_backend.communication.messaging.infrastructure.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.RealtimeOutboxJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.websocket.RealtimeBrokerConfig;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitOperations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * Verifies broker publication, retry scheduling and retention behaviour of the outbox dispatcher.
 */
class RealtimeOutboxDispatcherTest {

    /** Event fixture used by publication and retry scenarios. */
    private RealtimeOutboxEventEntity event;

    /** Mock repository supplying locked pending events. */
    private RealtimeOutboxJpaRepository outboxRepository;

    /** Mock broker publisher. */
    private RabbitTemplate rabbitTemplate;

    /** Dispatcher under test. */
    private RealtimeOutboxDispatcher dispatcher;

    /**
     * Creates a pending event and a dispatcher with the production routing key.
     */
    @BeforeEach
    void setUp() {
        event = new RealtimeOutboxEventEntity(
                "event-1",
                "MESSAGE_CREATED",
                "conversation-1",
                "{\"eventId\":\"event-1\"}",
                Instant.parse("2026-12-09T02:00:00Z"));
        outboxRepository = mock(RealtimeOutboxJpaRepository.class);
        rabbitTemplate = mock(RabbitTemplate.class);
        dispatcher = new RealtimeOutboxDispatcher(
                outboxRepository,
                rabbitTemplate,
                "message.lifecycle");
        when(outboxRepository.claimPending(any(Instant.class), eq(50)))
                .thenReturn(List.of(event));
    }

    /**
     * Publishes the claimed event and marks it published only after publisher confirmation.
     */
    @Test
    void dispatchesPendingEventAndWaitsForPublisherConfirmation() {
        RabbitOperations operations = mock(RabbitOperations.class);
        when(rabbitTemplate.invoke(any(RabbitOperations.OperationsCallback.class)))
                .thenAnswer(invocation -> {
                    RabbitOperations.OperationsCallback<?> callback = invocation.getArgument(0);
                    return callback.doInRabbit(operations);
                });

        dispatcher.dispatchPendingEvents();

        verify(operations).convertAndSend(
                RealtimeBrokerConfig.EXCHANGE_NAME,
                "message.lifecycle",
                event.getPayload());
        verify(operations).waitForConfirmsOrDie(5_000L);
        assertNotNull(event.getPublishedAt());
        assertEquals(0, event.getAttempts());
        assertNull(event.getLastError());
    }

    /**
     * Retains a failed publication and schedules the first retry after one second.
     */
    @Test
    void recordsBrokerFailureAndSchedulesFirstRetry() {
        when(rabbitTemplate.invoke(any(RabbitOperations.OperationsCallback.class)))
                .thenThrow(new IllegalStateException("broker unavailable"));
        Instant beforeDispatch = Instant.now();

        dispatcher.dispatchPendingEvents();

        assertEquals(1, event.getAttempts());
        assertEquals("broker unavailable", event.getLastError());
        assertNull(event.getPublishedAt());
        Duration retryDelay = Duration.between(beforeDispatch, event.getAvailableAt());
        assertTrue(retryDelay.toMillis() >= 900);
        assertTrue(retryDelay.toMillis() <= 2_000);
    }

    /**
     * Schedules a retry when RabbitMQ rejects or times out the publisher confirmation.
     */
    @Test
    void publisherConfirmationFailureSchedulesRetry() {
        RabbitOperations operations = mock(RabbitOperations.class);
        doThrow(new IllegalStateException("publisher confirmation timed out"))
                .when(operations).waitForConfirmsOrDie(5_000L);
        when(rabbitTemplate.invoke(any(RabbitOperations.OperationsCallback.class)))
                .thenAnswer(invocation -> {
                    RabbitOperations.OperationsCallback<?> callback = invocation.getArgument(0);
                    return callback.doInRabbit(operations);
                });

        dispatcher.dispatchPendingEvents();

        assertEquals(1, event.getAttempts());
        assertEquals("publisher confirmation timed out", event.getLastError());
        assertNull(event.getPublishedAt());
    }

    /**
     * Caps exponential retry scheduling at the configured five-minute limit.
     */
    @Test
    void capsRetryDelayAtFiveMinutes() {
        for (int attempt = 0; attempt < 9; attempt++) {
            event.markFailed(
                    new IllegalStateException("previous broker failure"),
                    Instant.now());
        }
        when(rabbitTemplate.invoke(any(RabbitOperations.OperationsCallback.class)))
                .thenThrow(new IllegalStateException("broker unavailable"));
        Instant beforeDispatch = Instant.now();

        dispatcher.dispatchPendingEvents();

        assertEquals(10, event.getAttempts());
        Duration retryDelay = Duration.between(beforeDispatch, event.getAvailableAt());
        assertTrue(retryDelay.getSeconds() >= 299);
        assertTrue(retryDelay.getSeconds() <= 300);
    }

    /**
     * Avoids broker calls when no eligible outbox events are available.
     */
    @Test
    void skipsBrokerWhenThereAreNoPendingEvents() {
        when(outboxRepository.claimPending(any(Instant.class), eq(50)))
                .thenReturn(List.of());

        dispatcher.dispatchPendingEvents();

        verify(rabbitTemplate, never())
                .invoke(any(RabbitOperations.OperationsCallback.class));
    }

    /**
     * Removes only records whose successful publication time is older than seven days.
     */
    @Test
    void cleansPublishedEventsUsingSevenDayRetentionCutoff() {
        Instant beforeCleanup = Instant.now();

        dispatcher.cleanupPublishedEvents();

        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(outboxRepository).deleteByPublishedAtBefore(cutoffCaptor.capture());
        long retentionMillis = Duration.between(cutoffCaptor.getValue(), beforeCleanup).toMillis();
        long sevenDaysMillis = Duration.ofDays(7).toMillis();
        assertTrue(retentionMillis >= sevenDaysMillis - 1_000);
        assertTrue(retentionMillis <= sevenDaysMillis + 1_000);
    }
}
