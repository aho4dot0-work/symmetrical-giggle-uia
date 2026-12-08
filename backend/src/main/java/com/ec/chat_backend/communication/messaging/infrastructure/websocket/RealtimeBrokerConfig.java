package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;

/**
 * Declares the fan-out broker topology used to distribute committed events to
 * every running Backend instance.
 *
 * <p>Each instance receives its own exclusive auto-delete queue. A shared work
 * queue would be incorrect because it would deliver an event to only one
 * instance, leaving WebSocket sessions connected to other instances uninformed.
 */
@Configuration
@ConditionalOnProperty(prefix = "app.realtime.broker", name = "enabled", havingValue = "true")
@EnableRabbit
public class RealtimeBrokerConfig {

    /** Durable exchange receiving events published by the outbox dispatcher. */
    public static final String EXCHANGE_NAME = "chat.realtime.events";

    /** @return durable fan-out exchange for instance-wide event distribution */
    @Bean
    public FanoutExchange realtimeEventsExchange() {
        return new FanoutExchange(EXCHANGE_NAME, true, false);
    }

    /**
     * Creates an ephemeral queue dedicated to this Backend instance.
     *
     * @return exclusive, auto-delete queue bound to the fan-out exchange
     */
    @Bean
    public Queue realtimeEventsQueue() {
        return new AnonymousQueue();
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
            Queue realtimeEventsQueue,
            FanoutExchange realtimeEventsExchange) {
        return BindingBuilder.bind(realtimeEventsQueue).to(realtimeEventsExchange);
    }
}
