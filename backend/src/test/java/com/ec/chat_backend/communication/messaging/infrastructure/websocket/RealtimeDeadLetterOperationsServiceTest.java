package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimePayload;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Envelope;
import com.rabbitmq.client.GetResponse;
import com.rabbitmq.client.ReturnListener;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.ChannelCallback;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.core.Queue;
import tools.jackson.databind.ObjectMapper;

/**
 * Tests the safety checks and acknowledgement behaviour of dead-letter operations.
 */
class RealtimeDeadLetterOperationsServiceTest {

    /** Shared durable queue containing rejected real-time events. */
    private static final String DEAD_LETTER_QUEUE = "chat.realtime.events.dead";

    /** Original queue owned by this Backend instance. */
    private static final String INSTANCE_QUEUE = "amq.gen-instance-1";

    /** Event body used by the isolated broker callback tests. */
    private static final byte[] EVENT_BODY = "event-payload".getBytes(StandardCharsets.UTF_8);

    /** Mocked RabbitMQ template executing callbacks against the test channel. */
    private RabbitTemplate rabbitTemplate;

    /** Mocked AMQP channel used to verify acknowledgement and publish operations. */
    private Channel channel;

    /** Event envelope parser. */
    private ObjectMapper objectMapper;

    /** Current message lookup port. */
    private MessageRepository messageRepository;

    /** Operations service under test. */
    private RealtimeDeadLetterOperationsService service;

    /** Current message snapshot represented by the event. */
    private Message message;

    /** Event envelope and payload expected by the replay operation. */
    private MessageRealtimeEvent event;

    /** Delivery returned by RabbitMQ basic.get. */
    private GetResponse delivery;

    /**
     * Creates a service whose broker callbacks run synchronously against a mock channel.
     *
     * @throws Exception when a callback setup fails
     */
    @BeforeEach
    void setUp() throws Exception {
        rabbitTemplate = mock(RabbitTemplate.class);
        channel = mock(Channel.class);
        objectMapper = mock(ObjectMapper.class);
        messageRepository = mock(MessageRepository.class);

        Queue deadLetterQueue = new Queue(DEAD_LETTER_QUEUE, true);
        Queue instanceQueue = new Queue(INSTANCE_QUEUE, false, true, true);
        service = new RealtimeDeadLetterOperationsService(
                rabbitTemplate,
                objectMapper,
                messageRepository,
                deadLetterQueue,
                instanceQueue);

        message = Message.builder()
                .id("message-1")
                .conversationId("conversation-1")
                .senderId("sender-1")
                .content("Hello")
                .clientMessageId("client-message-1")
                .status(MessageStatus.SENT)
                .createdAt(Instant.parse("2026-12-08T10:00:00Z"))
                .version(0)
                .attachments(List.of())
                .build();
        event = new MessageRealtimeEvent(
                "event-1",
                "MESSAGE_CREATED",
                Instant.parse("2026-12-08T10:00:01Z"),
                "conversation-1",
                1,
                MessageRealtimePayload.from(message));

        AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                .headers(Map.of("x-first-death-queue", INSTANCE_QUEUE))
                .build();
        delivery = new GetResponse(
                new Envelope(7L, false, "", DEAD_LETTER_QUEUE),
                properties,
                EVENT_BODY,
                0);

        when(rabbitTemplate.execute(any(ChannelCallback.class))).thenAnswer(invocation -> {
            ChannelCallback<Object> callback = invocation.getArgument(0);
            return callback.doInRabbit(channel);
        });
        when(channel.basicGet(DEAD_LETTER_QUEUE, false)).thenReturn(delivery);
        when(objectMapper.readValue(any(byte[].class), eq(MessageRealtimeEvent.class))).thenReturn(event);
        when(messageRepository.findById("message-1")).thenReturn(Optional.of(message));
    }

    /**
     * Keeps a valid previewed event in the dead-letter queue.
     */
    @Test
    void peekReturnsMetadataAndRequeuesTheDelivery() throws Exception {
        Optional<RealtimeDeadLetterOperationsService.DeadLetterPreview> result = service.peek();

        assertTrue(result.isPresent());
        assertTrue(result.get().valid());
        assertEquals("event-1", result.get().eventId());
        assertEquals("MATCH", result.get().stateAssessment());
        verify(channel).basicNack(7L, false, true);
        verify(channel, never()).basicAck(7L, false);
    }

    /**
     * Replays a current event to its original queue and acknowledges only after confirmation.
     */
    @Test
    void replayPublishesToOriginalQueueAndAcknowledgesDelivery() throws Exception {
        RealtimeDeadLetterOperationsService.ReplayResult result = service.replay("event-1");

        assertEquals("event-1", result.eventId());
        assertEquals(INSTANCE_QUEUE, result.targetQueue());
        assertEquals(1, result.replayCount());
        verify(channel).confirmSelect();
        verify(channel).basicPublish(
                eq(""),
                eq(INSTANCE_QUEUE),
                eq(true),
                any(AMQP.BasicProperties.class),
                eq(EVENT_BODY));
        verify(channel).waitForConfirmsOrDie(5_000L);
        verify(channel).basicAck(7L, false);
        verify(channel, never()).basicNack(7L, false, true);
    }

    /**
     * Leaves a delivery in the dead-letter queue when it belongs to another instance.
     */
    @Test
    void replayRejectsDeliveryOwnedByAnotherInstance() throws Exception {
        AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                .headers(Map.of("x-first-death-queue", "amq.gen-other-instance"))
                .build();
        GetResponse otherInstanceDelivery = new GetResponse(
                new Envelope(8L, false, "", DEAD_LETTER_QUEUE),
                properties,
                EVENT_BODY,
                0);
        when(channel.basicGet(DEAD_LETTER_QUEUE, false)).thenReturn(otherInstanceDelivery);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.replay("event-1"));

        assertTrue(exception.getMessage().contains("another Backend instance"));
        verify(channel).basicNack(8L, false, true);
        verify(channel, never()).basicPublish(
                any(String.class),
                any(String.class),
                anyBoolean(),
                any(AMQP.BasicProperties.class),
                any(byte[].class));
    }

    /**
     * Refuses to replay an event whose payload no longer matches the current message.
     */
    @Test
    void replayRejectsStaleMessageSnapshot() throws Exception {
        message.setContent("A newer message version");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.replay("event-1"));

        assertTrue(exception.getMessage().contains("current message state differs"));
        verify(channel).basicNack(7L, false, true);
        verify(channel, never()).basicPublish(
                any(String.class),
                any(String.class),
                anyBoolean(),
                any(AMQP.BasicProperties.class),
                any(byte[].class));
    }

    /**
     * Enforces the operator replay limit stored in broker message headers.
     */
    @Test
    void replayRejectsDeliveryAtReplayLimit() throws Exception {
        AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                .headers(Map.of(
                        "x-first-death-queue", INSTANCE_QUEUE,
                        "x-replay-count", 3))
                .build();
        GetResponse exhaustedDelivery = new GetResponse(
                new Envelope(9L, false, "", DEAD_LETTER_QUEUE),
                properties,
                EVENT_BODY,
                0);
        when(channel.basicGet(DEAD_LETTER_QUEUE, false)).thenReturn(exhaustedDelivery);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.replay("event-1"));

        assertTrue(exception.getMessage().contains("replay limit"));
        verify(channel).basicNack(9L, false, true);
        verify(channel, never()).basicPublish(
                any(String.class),
                any(String.class),
                any(Boolean.class),
                any(AMQP.BasicProperties.class),
                any(byte[].class));
    }

    /**
     * Leaves the delivery available when RabbitMQ cannot confirm the replay publication.
     */
    @Test
    void replayRequeuesDeliveryWhenPublisherConfirmationFails() throws Exception {
        org.mockito.Mockito.doThrow(new java.io.IOException("publisher confirmation failed"))
                .when(channel).waitForConfirmsOrDie(5_000L);

        assertThrows(RuntimeException.class, () -> service.replay("event-1"));

        verify(channel).basicNack(7L, false, true);
        verify(channel, never()).basicAck(7L, false);
    }

    /**
     * Keeps the original delivery when the broker returns an unroutable replay.
     */
    @Test
    void replayRequeuesDeliveryWhenOriginalQueueReturnsMessage() throws Exception {
        AtomicReference<ReturnListener> returnListener = new AtomicReference<>();
        doAnswer(invocation -> {
            returnListener.set(invocation.getArgument(0));
            return null;
        }).when(channel).addReturnListener(any(ReturnListener.class));
        doAnswer(invocation -> {
            returnListener.get().handleReturn(
                    312,
                    "NO_ROUTE",
                    "",
                    INSTANCE_QUEUE,
                    invocation.getArgument(3),
                    invocation.getArgument(4));
            return null;
        }).when(channel).basicPublish(
                eq(""),
                eq(INSTANCE_QUEUE),
                eq(true),
                any(AMQP.BasicProperties.class),
                eq(EVENT_BODY));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.replay("event-1"));

        assertTrue(exception.getMessage().contains("queue rejected the replay"));
        verify(channel).basicNack(7L, false, true);
        verify(channel, never()).basicAck(7L, false);
    }

    /**
     * Rejects a request without an event identifier before reading the queue.
     */
    @Test
    void replayRequiresAnEventIdentifier() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> service.replay(" "));
        verify(channel, never()).basicGet(DEAD_LETTER_QUEUE, false);
    }
}
