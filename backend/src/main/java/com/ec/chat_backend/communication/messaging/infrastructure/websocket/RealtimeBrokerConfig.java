package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import java.util.Map;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the fan-out and dead-letter topology for real-time event delivery.
 *
 * <p>Each Backend instance receives an exclusive auto-delete queue. Failed
 * deliveries are routed to a durable dead-letter queue after the listener retry
 * policy is exhausted, allowing operators to inspect and replay affected events.
 */
@Configuration
@ConditionalOnProperty(prefix = "app.realtime.broker", name = "enabled", havingValue = "true")
@EnableRabbit
public class RealtimeBrokerConfig {

    /** Durable exchange receiving events published by the outbox dispatcher. */
    public static final String EXCHANGE_NAME = "chat.realtime.events";

    /** Durable exchange receiving rejected or exhausted deliveries. */
    public static final String DEAD_LETTER_EXCHANGE_NAME = "chat.realtime.events.dlx";

    /** Durable queue retaining events that exhausted consumer retries. */
    public static final String DEAD_LETTER_QUEUE_NAME = "chat.realtime.events.dead";

    /** Routing key used by the dead-letter exchange. */
    public static final String DEAD_LETTER_ROUTING_KEY = "realtime.failed";

    /** @return durable fan-out exchange for instance-wide event distribution */
    @Bean
    public FanoutExchange realtimeEventsExchange() {
        return new FanoutExchange(EXCHANGE_NAME, true, false);
    }

    /** @return durable direct exchange for failed event delivery */
    @Bean
    public DirectExchange realtimeEventsDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE_NAME, true, false);
    }

    /**
     * Creates an ephemeral queue dedicated to this Backend instance.
     *
     * @return exclusive, auto-delete queue with dead-letter routing configured
     */
    @Bean
    public Queue realtimeEventsQueue(
            @Value("${app.realtime.broker.instance-id}") String instanceId) {
        return createInstanceQueue(instanceId);
    }

    /**
     * Creates the exclusive queue for a named Backend instance.
     *
     * <p>The queue name remains stable when the same instance restarts. RabbitMQ
     * removes the exclusive queue with its owning connection, while the durable
     * dead-letter queue retains the original queue name for a later replay.
     *
     * @param instanceId stable identifier unique to one concurrently running Backend instance
     * @return exclusive, auto-delete queue with dead-letter routing configured
     */
    public Queue createInstanceQueue(String instanceId) {
        String normalizedInstanceId = instanceId == null ? "" : instanceId.trim();
        if (!normalizedInstanceId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException(
                    "The Realtime broker instance ID must contain 1 to 128 letters, digits, dots, underscores or hyphens");
        }

        return new Queue(
                "chat.realtime.events.instance." + normalizedInstanceId,
                false,
                true,
                true,
                Map.of(
                        "x-dead-letter-exchange", DEAD_LETTER_EXCHANGE_NAME,
                        "x-dead-letter-routing-key", DEAD_LETTER_ROUTING_KEY));
    }

    /** @return durable queue retaining events that could not be dispatched */
    @Bean
    public Queue realtimeEventsDeadLetterQueue() {
        return new Queue(DEAD_LETTER_QUEUE_NAME, true);
    }

    /**
     * Binds this instance's queue to the shared fan-out exchange.
     *
     * @param realtimeEventsQueue instance-specific queue
     * @param realtimeEventsExchange shared exchange
     * @return binding that broadcasts every event to this instance
     */
    @Bean
    public Binding realtimeEventsBinding(
            @Qualifier("realtimeEventsQueue") Queue realtimeEventsQueue,
            FanoutExchange realtimeEventsExchange) {
        return BindingBuilder.bind(realtimeEventsQueue).to(realtimeEventsExchange);
    }

    /**
     * Binds the durable dead-letter queue to the failed-delivery exchange.
     *
     * @param realtimeEventsDeadLetterQueue durable failed-event queue
     * @param realtimeEventsDeadLetterExchange dead-letter exchange
     * @return binding used by RabbitMQ when a delivery is rejected
     */
    @Bean
    public Binding realtimeEventsDeadLetterBinding(
            @Qualifier("realtimeEventsDeadLetterQueue") Queue realtimeEventsDeadLetterQueue,
            DirectExchange realtimeEventsDeadLetterExchange) {
        return BindingBuilder.bind(realtimeEventsDeadLetterQueue)
                .to(realtimeEventsDeadLetterExchange)
                .with(DEAD_LETTER_ROUTING_KEY);
    }
}
