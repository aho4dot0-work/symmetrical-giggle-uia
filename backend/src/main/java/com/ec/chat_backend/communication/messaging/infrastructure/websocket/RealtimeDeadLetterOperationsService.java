package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimePayload;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.GetResponse;
import com.rabbitmq.client.LongString;
import com.rabbitmq.client.ReturnListener;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Inspects and replays failed real-time deliveries retained by RabbitMQ.
 *
 * <p>Replay is restricted to the original instance queue recorded by RabbitMQ.
 * The service also compares the complete event payload with the current message
 * aggregate before publishing, preventing stale snapshots from being replayed.
 */
@Service
@ConditionalOnProperty(prefix = "app.realtime.broker", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "app.realtime.dlq", name = "operations-enabled", havingValue = "true")
public class RealtimeDeadLetterOperationsService {

    /** Maximum number of operator-initiated replays for one delivery. */
    private static final int MAX_REPLAY_ATTEMPTS = 3;

    /** Publisher confirmation timeout for one replay operation. */
    private static final long PUBLISH_CONFIRM_TIMEOUT_MILLIS = 5_000L;

    /** RabbitMQ header containing the queue that first dead-lettered the message. */
    private static final String FIRST_DEATH_QUEUE_HEADER = "x-first-death-queue";

    /** RabbitMQ header containing the most recent dead-letter reason. */
    private static final String LAST_DEATH_REASON_HEADER = "x-last-death-reason";

    /** Application header tracking bounded operator replay attempts. */
    private static final String REPLAY_COUNT_HEADER = "x-replay-count";

    /** RabbitMQ connection used for queue inspection and confirmed publishing. */
    private final RabbitTemplate rabbitTemplate;

    /** Parser for the versioned real-time event envelope. */
    private final ObjectMapper objectMapper;

    /** Repository used to compare a failed event with the current message state. */
    private final MessageRepository messageRepository;

    /** Durable queue retaining failed real-time deliveries. */
    private final org.springframework.amqp.core.Queue deadLetterQueue;

    /** Exclusive queue owned by the Backend instance handling this operation. */
    private final org.springframework.amqp.core.Queue instanceQueue;

    /**
     * Creates the operations service.
     *
     * @param rabbitTemplate RabbitMQ operations template
     * @param objectMapper event envelope parser
     * @param messageRepository current message aggregate repository
     * @param deadLetterQueue durable queue retaining failed deliveries
     * @param instanceQueue exclusive queue owned by this Backend instance
     */
    public RealtimeDeadLetterOperationsService(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper,
            MessageRepository messageRepository,
            @Qualifier("realtimeEventsDeadLetterQueue") org.springframework.amqp.core.Queue deadLetterQueue,
            @Qualifier("realtimeEventsQueue") org.springframework.amqp.core.Queue instanceQueue) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.messageRepository = messageRepository;
        this.deadLetterQueue = deadLetterQueue;
        this.instanceQueue = instanceQueue;
    }

    /**
     * Reads the current queue depth and the local instance queue name.
     *
     * @return ready-message count, consumer count, and local queue identity
     */
    public DeadLetterQueueStatus status() {
        return rabbitTemplate.execute(channel -> {
            AMQP.Queue.DeclareOk queue = channel.queueDeclarePassive(deadLetterQueue.getName());
            return new DeadLetterQueueStatus(
                    deadLetterQueue.getName(),
                    queue.getMessageCount(),
                    queue.getConsumerCount(),
                    instanceQueue.getName());
        });
    }

    /**
     * Inspects the head message without removing it from the dead-letter queue.
     *
     * @return metadata for the oldest ready delivery, or an empty result
     */
    @Transactional(readOnly = true)
    public Optional<DeadLetterPreview> peek() {
        return rabbitTemplate.execute(channel -> {
            GetResponse delivery = channel.basicGet(deadLetterQueue.getName(), false);
            if (delivery == null) {
                return Optional.empty();
            }

            try {
                return Optional.of(toPreview(delivery));
            } finally {
                channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, true);
            }
        });
    }

    /**
     * Replays the head delivery to the original active Backend instance.
     *
     * <p>The caller supplies the event ID observed through {@link #peek()}.
     * The service verifies the event ID, original queue, replay limit, and
     * current message snapshot. It publishes to the original instance queue
     * with publisher confirms before acknowledging the dead-letter delivery.
     *
     * @param expectedEventId event ID explicitly confirmed by the operator
     * @return replay result with the target queue and updated replay count
     */
    @Transactional(readOnly = true)
    public ReplayResult replay(String expectedEventId) {
        if (expectedEventId == null || expectedEventId.isBlank()) {
            throw new IllegalArgumentException("An event ID is required for replay");
        }

        return rabbitTemplate.execute(channel -> {
            GetResponse delivery = channel.basicGet(deadLetterQueue.getName(), false);
            if (delivery == null) {
                throw new IllegalStateException("The dead-letter queue is empty");
            }

            long deliveryTag = delivery.getEnvelope().getDeliveryTag();
            boolean acknowledged = false;
            try {
                MessageRealtimeEvent event = readEvent(delivery.getBody());
                validateEvent(event);

                if (!expectedEventId.equals(event.eventId())) {
                    throw new IllegalStateException(
                            "The head delivery changed; inspect the queue again before replaying");
                }

                Map<String, Object> headers = headers(delivery);
                String originalQueue = headerText(headers.get(FIRST_DEATH_QUEUE_HEADER));
                if (originalQueue == null || !originalQueue.equals(instanceQueue.getName())) {
                    throw new IllegalStateException(
                            "This delivery belongs to another Backend instance; replay it from the original instance");
                }

                int replayCount = replayCount(headers);
                if (replayCount < 0 || replayCount >= MAX_REPLAY_ATTEMPTS) {
                    throw new IllegalStateException(
                            "The delivery has reached the operator replay limit");
                }

                Message currentMessage = messageRepository.findById(event.payload().id())
                        .orElseThrow(() -> new IllegalStateException(
                                "The message no longer exists; use REST synchronization instead"));
                if (!MessageRealtimePayload.from(currentMessage).equals(event.payload())) {
                    throw new IllegalStateException(
                            "The current message state differs from the failed event; use REST synchronization instead");
                }

                channel.queueDeclarePassive(originalQueue);
                AtomicReference<String> returnedMessage = new AtomicReference<>();
                ReturnListener returnListener = (replyCode, replyText, exchange, routingKey, properties, body) ->
                        returnedMessage.set(replyText);
                channel.addReturnListener(returnListener);
                try {
                    channel.confirmSelect();
                    channel.basicPublish(
                            "",
                            originalQueue,
                            true,
                            replayProperties(delivery.getProps(), event.eventId(), replayCount + 1),
                            delivery.getBody());
                    channel.waitForConfirmsOrDie(PUBLISH_CONFIRM_TIMEOUT_MILLIS);
                    if (returnedMessage.get() != null) {
                        throw new IllegalStateException(
                                "The original instance queue rejected the replay; the delivery remains in the dead-letter queue");
                    }
                } finally {
                    channel.removeReturnListener(returnListener);
                }

                channel.basicAck(deliveryTag, false);
                acknowledged = true;

                return new ReplayResult(
                        event.eventId(),
                        event.payload().id(),
                        originalQueue,
                        replayCount + 1,
                        Instant.now());
            } catch (Exception exception) {
                if (!acknowledged) {
                    try {
                        channel.basicNack(deliveryTag, false, true);
                    } catch (Exception nackException) {
                        exception.addSuppressed(nackException);
                    }
                }
                if (exception instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new IllegalStateException("The real-time delivery could not be replayed", exception);
            }
        });
    }

    /**
     * Creates a metadata-only view of one dead-letter delivery.
     *
     * @param delivery message returned by RabbitMQ basic.get
     * @return event metadata and current-state comparison
     */
    private DeadLetterPreview toPreview(GetResponse delivery) {
        Map<String, Object> headers = headers(delivery);
        String originalQueue = headerText(headers.get(FIRST_DEATH_QUEUE_HEADER));
        String deathReason = headerText(headers.get(LAST_DEATH_REASON_HEADER));
        int replayCount = replayCount(headers);

        MessageRealtimeEvent event;
        try {
            event = readEvent(delivery.getBody());
            validateEvent(event);
        } catch (RuntimeException exception) {
            return new DeadLetterPreview(
                    false, null, null, null, null, null, null,
                    originalQueue, deathReason, replayCount, false, "INVALID_EVENT");
        }

        Optional<Message> currentMessage = messageRepository.findById(event.payload().id());
        if (currentMessage.isEmpty()) {
            return new DeadLetterPreview(
                    true, event.eventId(), event.eventType(), event.occurredAt(),
                    event.conversationId(), event.payload().id(), event.payload().version(),
                    originalQueue, deathReason, replayCount, false, "MESSAGE_NOT_FOUND");
        }

        boolean stateMatches = MessageRealtimePayload.from(currentMessage.get()).equals(event.payload());
        return new DeadLetterPreview(
                true,
                event.eventId(),
                event.eventType(),
                event.occurredAt(),
                event.conversationId(),
                event.payload().id(),
                event.payload().version(),
                originalQueue,
                deathReason,
                replayCount,
                stateMatches,
                stateMatches ? "MATCH" : "MESSAGE_STATE_CHANGED");
    }

    /**
     * Deserializes one retained event envelope.
     *
     * @param body serialized event bytes
     * @return parsed event
     */
    private MessageRealtimeEvent readEvent(byte[] body) {
        try {
            return objectMapper.readValue(body, MessageRealtimeEvent.class);
        } catch (Exception exception) {
            throw new IllegalStateException("The dead-letter payload is not valid event JSON", exception);
        }
    }

    /**
     * Checks the event fields required for safe message-state comparison.
     *
     * @param event parsed event envelope
     */
    private void validateEvent(MessageRealtimeEvent event) {
        if (event == null
                || event.eventId() == null
                || event.eventId().isBlank()
                || event.occurredAt() == null
                || event.conversationId() == null
                || event.conversationId().isBlank()
                || event.schemaVersion() != 1
                || event.payload() == null
                || event.payload().id() == null
                || event.payload().id().isBlank()
                || event.payload().version() == null
                || !event.conversationId().equals(event.payload().conversationId())
                || !("MESSAGE_CREATED".equals(event.eventType())
                        || "MESSAGE_UPDATED".equals(event.eventType())
                        || "MESSAGE_DELETED".equals(event.eventType()))) {
            throw new IllegalStateException("The dead-letter payload has an unsupported event envelope");
        }
    }

    /**
     * Returns the headers attached to a broker delivery.
     *
     * @param delivery broker delivery
     * @return immutable or empty header map
     */
    private Map<String, Object> headers(GetResponse delivery) {
        Map<String, Object> messageHeaders = delivery.getProps().getHeaders();
        return messageHeaders == null ? Map.of() : messageHeaders;
    }

    /**
     * Converts a RabbitMQ header value into readable text.
     *
     * @param value raw header value
     * @return decoded header text, or null when absent
     */
    private String headerText(Object value) {
        if (value instanceof LongString longString) {
            return new String(longString.getBytes(), StandardCharsets.UTF_8);
        }
        if (value instanceof byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        return value == null ? null : value.toString();
    }

    /**
     * Reads the number of previous operator replay attempts.
     *
     * @param headers broker message headers
     * @return replay count, or a negative value for malformed metadata
     */
    private int replayCount(Map<String, Object> headers) {
        Object value = headers.get(REPLAY_COUNT_HEADER);
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(headerText(value));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    /**
     * Copies original message properties and increments the replay counter.
     *
     * @param original original dead-letter properties
     * @param eventId stable event identifier
     * @param nextReplayCount replay count after this operation
     * @return properties for the republished event
     */
    private AMQP.BasicProperties replayProperties(
            AMQP.BasicProperties original,
            String eventId,
            int nextReplayCount) {
        Map<String, Object> replayHeaders = new HashMap<>();
        if (original.getHeaders() != null) {
            replayHeaders.putAll(original.getHeaders());
        }
        replayHeaders.put(REPLAY_COUNT_HEADER, nextReplayCount);

        return new AMQP.BasicProperties.Builder()
                .contentType(original.getContentType())
                .contentEncoding(original.getContentEncoding())
                .headers(replayHeaders)
                .deliveryMode(original.getDeliveryMode() == null ? 2 : original.getDeliveryMode())
                .priority(original.getPriority())
                .correlationId(original.getCorrelationId())
                .replyTo(original.getReplyTo())
                .expiration(original.getExpiration())
                .messageId(eventId)
                .timestamp(original.getTimestamp())
                .type(original.getType())
                .userId(original.getUserId())
                .appId(original.getAppId())
                .clusterId(original.getClusterId())
                .build();
    }

    /** Queue-level information used by operations monitoring. */
    public record DeadLetterQueueStatus(
            String queueName,
            int messagesReady,
            int consumers,
            String localInstanceQueueName) {
    }

    /** Metadata for the oldest retained event without exposing message content. */
    public record DeadLetterPreview(
            boolean valid,
            String eventId,
            String eventType,
            Instant occurredAt,
            String conversationId,
            String messageId,
            Integer messageVersion,
            String originalQueue,
            String deathReason,
            int replayCount,
            boolean messageStateMatches,
            String stateAssessment) {
    }

    /** Result returned after a confirmed replay to the original instance queue. */
    public record ReplayResult(
            String eventId,
            String messageId,
            String targetQueue,
            int replayCount,
            Instant replayedAt) {
    }
}
