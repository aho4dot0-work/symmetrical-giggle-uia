package com.ec.chat_backend.communication.messaging.infrastructure.storage;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.RealtimeOutboxJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.websocket.RealtimeBrokerConfig;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Publishes committed outbox records to the shared RabbitMQ fan-out exchange.
 *
 * <p>Rows are claimed with PostgreSQL {@code FOR UPDATE SKIP LOCKED}; each
 * dispatcher instance therefore processes a disjoint batch. Publisher confirms
 * are required before a row is marked published. Delivery is at-least-once:
 * a process failure after broker confirmation but before database commit can
 * cause a duplicate, so consumers must use the stable event ID for deduplication.
 */
@Component
@ConditionalOnProperty(prefix = "app.realtime.broker", name = "enabled", havingValue = "true")
public class RealtimeOutboxDispatcher {

    /** Maximum number of pending events claimed in one transaction. */
    private static final int BATCH_SIZE = 50;

    /** Maximum retry delay, in seconds. */
    private static final long MAX_RETRY_DELAY_SECONDS = 300;

    /** Durable event records awaiting broker publication. */
    private final RealtimeOutboxJpaRepository outboxRepository;

    /** RabbitMQ publisher configured for publisher confirms. */
    private final RabbitTemplate rabbitTemplate;

    /** Routing key retained for exchange compatibility; fan-out ignores it. */
    private final String routingKey;

    /**
     * Creates the outbox dispatcher.
     *
     * @param outboxRepository repository for pending event records
     * @param rabbitTemplate RabbitMQ publisher
     * @param routingKey configured event routing key
     */
    public RealtimeOutboxDispatcher(
            RealtimeOutboxJpaRepository outboxRepository,
            RabbitTemplate rabbitTemplate,
            @Value("${app.realtime.outbox.routing-key:message.lifecycle}") String routingKey) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.routingKey = routingKey;
    }

    /** Polls the outbox periodically and processes one bounded batch. */
    @Scheduled(fixedDelayString = "${app.realtime.outbox.poll-interval:PT1S}")
    @Transactional
    public void dispatchPendingEvents() {
        List<RealtimeOutboxEventEntity> pending =
                outboxRepository.claimPending(Instant.now(), BATCH_SIZE);
        if (pending.isEmpty()) {
            return;
        }

        try {
            rabbitTemplate.invoke(operations -> {
                for (RealtimeOutboxEventEntity event : pending) {
                    operations.convertAndSend(
                            RealtimeBrokerConfig.EXCHANGE_NAME,
                            routingKey,
                            event.getPayload());
                }
                operations.waitForConfirmsOrDie(5_000);
                return null;
            });
            pending.forEach(RealtimeOutboxEventEntity::markPublished);
        } catch (RuntimeException exception) {
            Instant failedAt = Instant.now();
            for (RealtimeOutboxEventEntity event : pending) {
                long delay = Math.min(
                        MAX_RETRY_DELAY_SECONDS,
                        1L << Math.min(event.getAttempts(), 8));
                event.markFailed(exception, failedAt.plus(Duration.ofSeconds(delay)));
            }
        }
    }

    /**
     * Removes published event records after the operational retention window.
     *
     * <p>Pending and failed events are never deleted by this maintenance task.
     */
    @Scheduled(cron = "${app.realtime.outbox.cleanup-cron:0 30 3 * * *}")
    @Transactional
    public void cleanupPublishedEvents() {
        outboxRepository.deleteByPublishedAtBefore(Instant.now().minus(Duration.ofDays(7)));
    }

}
