package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimePayload;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.repository.RealtimeOutboxJpaRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.storage.RealtimeOutboxDispatcher;
import com.ec.chat_backend.communication.messaging.infrastructure.websocket.ConversationWebSocketHandler;
import com.ec.chat_backend.communication.messaging.infrastructure.websocket.RealtimeBrokerConfig;
import com.ec.chat_backend.communication.messaging.infrastructure.websocket.RealtimeBrokerEventListener;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.GetResponse;
import com.rabbitmq.client.LongString;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory.ConfirmType;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.ObjectMapper;

/**
 * Verifies that the fan-out topology delivers each event to every Backend instance queue.
 */
@Testcontainers(disabledWithoutDocker = true)
class RealtimeBrokerFanoutIntegrationTest {

    /** Isolated RabbitMQ broker used by the integration test. */
    @Container
    private static final RabbitMQContainer RABBITMQ =
            new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-management"))
                    .withAdminUser("test-user")
                    .withAdminPassword("test-password");

    /**
     * Keeps queue identity stable across restarts and distinct between active instances.
     */
    @Test
    void instanceQueueIdentityIsStableAndUnique() {
        RealtimeBrokerConfig brokerConfig = new RealtimeBrokerConfig();

        Queue firstInstanceQueue = brokerConfig.createInstanceQueue("backend-instance-a");
        Queue restartedInstanceQueue = brokerConfig.createInstanceQueue("backend-instance-a");
        Queue secondInstanceQueue = brokerConfig.createInstanceQueue("backend-instance-b");

        assertEquals(firstInstanceQueue.getName(), restartedInstanceQueue.getName());
        assertNotEquals(firstInstanceQueue.getName(), secondInstanceQueue.getName());
        assertThrows(
                IllegalArgumentException.class,
                () -> brokerConfig.createInstanceQueue("../invalid-instance"));
    }

    /**
     * Broadcasts one event to two independently declared instance queues.
     */
    @Test
    void fanoutExchangeDeliversEveryEventToEveryInstanceQueue() {
        CachingConnectionFactory connectionFactory =
                new CachingConnectionFactory(RABBITMQ.getHost(), RABBITMQ.getAmqpPort());
        connectionFactory.setUsername("test-user");
        connectionFactory.setPassword("test-password");

        try {
            RabbitAdmin admin = new RabbitAdmin(connectionFactory);
            FanoutExchange exchange = new FanoutExchange(
                    "chat.realtime.events.integration-test",
                    false,
                    true);
            AnonymousQueue firstInstanceQueue = new AnonymousQueue();
            AnonymousQueue secondInstanceQueue = new AnonymousQueue();

            admin.declareExchange(exchange);
            admin.declareQueue(firstInstanceQueue);
            admin.declareQueue(secondInstanceQueue);
            admin.declareBinding(BindingBuilder.bind(firstInstanceQueue).to(exchange));
            admin.declareBinding(BindingBuilder.bind(secondInstanceQueue).to(exchange));

            RabbitTemplate template = new RabbitTemplate(connectionFactory);
            String eventPayload = "{\"eventId\":\"event-1\",\"eventType\":\"MESSAGE_CREATED\"}";
            template.convertAndSend(exchange.getName(), "", eventPayload);

            assertEquals(eventPayload, template.receiveAndConvert(firstInstanceQueue.getName(), 5_000));
            assertEquals(eventPayload, template.receiveAndConvert(secondInstanceQueue.getName(), 5_000));
        } finally {
            connectionFactory.destroy();
        }
    }
    /**
     * Dispatches one broker event through two independent instance listeners and handlers.
     */
    @Test
    void fanoutEventReachesIndependentBackendInstanceListeners() throws Exception {
        CountDownLatch firstInstanceReceived = new CountDownLatch(1);
        CountDownLatch secondInstanceReceived = new CountDownLatch(1);
        MessageRealtimePayload payload = new MessageRealtimePayload(
                "message-1",
                "conversation-1",
                "sender-1",
                "Hello from the fan-out exchange",
                "client-message-1",
                "SENT",
                Instant.parse("2026-12-09T04:00:00Z"),
                null,
                null,
                null,
                null,
                null,
                0,
                List.of());
        MessageRealtimeEvent event = new MessageRealtimeEvent(
                "event-1",
                "MESSAGE_CREATED",
                Instant.parse("2026-12-09T04:00:01Z"),
                "conversation-1",
                1,
                payload);

        AnnotationConfigApplicationContext firstInstance =
                createBackendInstanceContext(
                        "backend-instance-a", event, firstInstanceReceived);
        AnnotationConfigApplicationContext secondInstance =
                createBackendInstanceContext(
                        "backend-instance-b", event, secondInstanceReceived);

        try {
            Queue firstQueue = firstInstance.getBean("realtimeEventsQueue", Queue.class);
            Queue secondQueue = secondInstance.getBean("realtimeEventsQueue", Queue.class);
            assertEquals(
                    "chat.realtime.events.instance.backend-instance-a",
                    firstQueue.getName());
            assertEquals(
                    "chat.realtime.events.instance.backend-instance-b",
                    secondQueue.getName());
            assertNotEquals(firstQueue.getName(), secondQueue.getName());

            RabbitTemplate publisher = new RabbitTemplate(
                    firstInstance.getBean(CachingConnectionFactory.class));
publisher.convertAndSend(RealtimeBrokerConfig.EXCHANGE_NAME, "", "{\"eventId\":\"event-1\"}");

            assertTrue(
                    firstInstanceReceived.await(5, TimeUnit.SECONDS),
                    "The first Backend instance did not receive the fan-out event");
            assertTrue(
                    secondInstanceReceived.await(5, TimeUnit.SECONDS),
                    "The second Backend instance did not receive the fan-out event");
        } finally {
            secondInstance.close();
            firstInstance.close();
        }
    }

    /**
     * Creates an isolated Spring application context with its own RabbitMQ connection.
     *
     * @param instanceId stable queue identity for this Backend instance
     * @param event parsed event returned by the test mapper
     * @param delivered latch completed by the local WebSocket handler
     * @return running context with an active RabbitMQ listener container
     */
    private AnnotationConfigApplicationContext createBackendInstanceContext(
            String instanceId,
            MessageRealtimeEvent event,
            CountDownLatch delivered) {
        CachingConnectionFactory connectionFactory = createConnectionFactory();
        ObjectMapper objectMapper = mock(ObjectMapper.class);
        when(objectMapper.readValue(any(String.class), eq(MessageRealtimeEvent.class)))
                .thenReturn(event);
        ConversationWebSocketHandler webSocketHandler =
                mock(ConversationWebSocketHandler.class);
        doAnswer(invocation -> {
            delivered.countDown();
            return null;
        }).when(webSocketHandler).onMessageEvent(any(MessageRealtimeEvent.class));

        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource(
                        "backend-instance-properties",
                        Map.of(
                                "app.realtime.broker.enabled", "true",
                                "app.realtime.broker.instance-id", instanceId)));
        context.registerBean(
                "connectionFactory",
                CachingConnectionFactory.class,
                () -> connectionFactory);
        context.registerBean(
                "rabbitAdmin",
                RabbitAdmin.class,
                () -> new RabbitAdmin(connectionFactory));
        context.registerBean(
                "rabbitListenerContainerFactory",
                SimpleRabbitListenerContainerFactory.class,
                () -> {
                    SimpleRabbitListenerContainerFactory factory =
                            new SimpleRabbitListenerContainerFactory();
                    factory.setConnectionFactory(connectionFactory);
                    factory.setMessageConverter(new SimpleMessageConverter());
                    return factory;
                });
        context.registerBean(ObjectMapper.class, () -> objectMapper);
        context.registerBean(ConversationWebSocketHandler.class, () -> webSocketHandler);
        context.register(RealtimeBrokerConfig.class, RealtimeBrokerEventListener.class);
        context.refresh();
        return context;
    }

    /**
     * Creates a separate RabbitMQ connection to represent one Backend instance.
     *
     * @return authenticated connection factory for the Testcontainers broker
     */
    private CachingConnectionFactory createConnectionFactory() {
        CachingConnectionFactory connectionFactory =
                new CachingConnectionFactory(RABBITMQ.getHost(), RABBITMQ.getAmqpPort());
        connectionFactory.setUsername("test-user");
        connectionFactory.setPassword("test-password");
        return connectionFactory;
    }

    /**
     * Retains an outbox event when the broker endpoint is unavailable and publishes it after recovery.
     */
    @Test
    void outboxEventRetriesAfterBrokerConnectionRecovery() {
        String payload = "{\"eventId\":\"event-recovery-1\"}";
        RealtimeOutboxEventEntity event = new RealtimeOutboxEventEntity(
                "event-recovery-1",
                "MESSAGE_CREATED",
                "conversation-recovery-1",
                payload,
                Instant.now());
        RealtimeOutboxJpaRepository outboxRepository = mock(RealtimeOutboxJpaRepository.class);
        when(outboxRepository.claimPending(any(Instant.class), eq(50)))
                .thenReturn(List.of(event));

        CachingConnectionFactory unavailableFactory =
                new CachingConnectionFactory("127.0.0.1", 1);
        unavailableFactory.setConnectionTimeout(500);
        try {
            RealtimeOutboxDispatcher unavailableDispatcher = new RealtimeOutboxDispatcher(
                    outboxRepository,
                    new RabbitTemplate(unavailableFactory),
                    "message.lifecycle");
            unavailableDispatcher.dispatchPendingEvents();
        } finally {
            unavailableFactory.destroy();
        }

        assertEquals(1, event.getAttempts());
        assertNull(event.getPublishedAt());
        assertNotNull(event.getLastError());

        CachingConnectionFactory recoveredFactory =
                new CachingConnectionFactory(RABBITMQ.getHost(), RABBITMQ.getAmqpPort());
        recoveredFactory.setUsername("test-user");
        recoveredFactory.setPassword("test-password");
        recoveredFactory.setPublisherConfirmType(ConfirmType.SIMPLE);
        try {
            RabbitAdmin admin = new RabbitAdmin(recoveredFactory);
            FanoutExchange exchange = new FanoutExchange(
                    RealtimeBrokerConfig.EXCHANGE_NAME,
                    true,
                    false);
            AnonymousQueue instanceQueue = new AnonymousQueue();
            admin.declareExchange(exchange);
            admin.declareQueue(instanceQueue);
            admin.declareBinding(BindingBuilder.bind(instanceQueue).to(exchange));

            RealtimeOutboxDispatcher recoveredDispatcher = new RealtimeOutboxDispatcher(
                    outboxRepository,
                    new RabbitTemplate(recoveredFactory),
                    "message.lifecycle");
            recoveredDispatcher.dispatchPendingEvents();

            assertEquals(1, event.getAttempts());
            assertNotNull(event.getPublishedAt());
            assertEquals(payload, new RabbitTemplate(recoveredFactory)
                    .receiveAndConvert(instanceQueue.getName(), 5_000));
            admin.deleteQueue(instanceQueue.getName());
        } finally {
            recoveredFactory.destroy();
        }
    }

    /**
     * Keeps a dead-lettered event available after RabbitMQ restarts and recreates its source queue.
     */
    @Test
    void deadLetterDeliverySurvivesBrokerRestartAndReachesRecreatedInstanceQueue()
            throws Exception {
        RealtimeBrokerConfig brokerConfig = new RealtimeBrokerConfig();
        String instanceId = "backend-restart-test";
        Queue originalInstanceQueue = brokerConfig.createInstanceQueue(instanceId);
        Queue deadLetterQueue = brokerConfig.realtimeEventsDeadLetterQueue();
        FanoutExchange exchange = brokerConfig.realtimeEventsExchange();
        DirectExchange deadLetterExchange = brokerConfig.realtimeEventsDeadLetterExchange();
        String payload = "{\"eventId\":\"event-broker-restart-1\"}";

        CachingConnectionFactory initialFactory = createConnectionFactory();
        try {
            RabbitAdmin admin = new RabbitAdmin(initialFactory);
            admin.declareExchange(exchange);
            admin.declareExchange(deadLetterExchange);
            admin.declareQueue(originalInstanceQueue);
            admin.declareQueue(deadLetterQueue);
            admin.declareBinding(
                    brokerConfig.realtimeEventsBinding(originalInstanceQueue, exchange));
            admin.declareBinding(
                    brokerConfig.realtimeEventsDeadLetterBinding(
                            deadLetterQueue, deadLetterExchange));

            RabbitTemplate template = new RabbitTemplate(initialFactory);
            template.execute(channel -> {
                channel.basicPublish(
                        exchange.getName(),
                        "",
                        false,
                        new AMQP.BasicProperties.Builder()
                                .contentType("application/json")
                                .deliveryMode(2)
                                .build(),
                        payload.getBytes(StandardCharsets.UTF_8));
                return null;
            });
            template.execute(channel -> {
                GetResponse delivery = channel.basicGet(originalInstanceQueue.getName(), false);
                assertNotNull(delivery);
                channel.basicReject(delivery.getEnvelope().getDeliveryTag(), false);
                return null;
            });

            assertEquals(1, awaitQueueDepth(template, deadLetterQueue.getName(), 1));
        } finally {
            initialFactory.destroy();
        }

        var stopResult = RABBITMQ.execInContainer("rabbitmqctl", "stop_app");
        assertEquals(0, stopResult.getExitCode(), stopResult.getStderr());
        var startResult = RABBITMQ.execInContainer("rabbitmqctl", "start_app");
        assertEquals(0, startResult.getExitCode(), startResult.getStderr());

        CachingConnectionFactory recoveredFactory = createConnectionFactory();
        try {
            RabbitAdmin recoveredAdmin = new RabbitAdmin(recoveredFactory);
            recoveredAdmin.declareExchange(exchange);
            recoveredAdmin.declareExchange(deadLetterExchange);
            recoveredAdmin.declareQueue(deadLetterQueue);

            Queue recreatedInstanceQueue = brokerConfig.createInstanceQueue(instanceId);
            assertEquals(originalInstanceQueue.getName(), recreatedInstanceQueue.getName());
            recoveredAdmin.declareQueue(recreatedInstanceQueue);
            recoveredAdmin.declareBinding(
                    brokerConfig.realtimeEventsBinding(recreatedInstanceQueue, exchange));
            recoveredAdmin.declareBinding(
                    brokerConfig.realtimeEventsDeadLetterBinding(
                            deadLetterQueue, deadLetterExchange));

            RabbitTemplate recoveredTemplate = new RabbitTemplate(recoveredFactory);
            assertEquals(1, awaitQueueDepth(recoveredTemplate, deadLetterQueue.getName(), 1));

            String retainedPayload = recoveredTemplate.execute(channel -> {
                GetResponse retainedDelivery = channel.basicGet(deadLetterQueue.getName(), false);
                assertNotNull(retainedDelivery);
                Object originalQueueHeader =
                        retainedDelivery.getProps().getHeaders().get("x-first-death-queue");
                String originalQueueName = originalQueueHeader instanceof LongString longString
                        ? new String(longString.getBytes(), StandardCharsets.UTF_8)
                        : String.valueOf(originalQueueHeader);
                assertEquals(originalInstanceQueue.getName(), originalQueueName);
                String body = new String(retainedDelivery.getBody(), StandardCharsets.UTF_8);
                channel.basicAck(retainedDelivery.getEnvelope().getDeliveryTag(), false);
                return body;
            });
            assertEquals(payload, retainedPayload);
            recoveredTemplate.convertAndSend(
                    "", recreatedInstanceQueue.getName(), retainedPayload);
            assertEquals(
                    payload,
                    recoveredTemplate.receiveAndConvert(recreatedInstanceQueue.getName(), 5_000));
        } finally {
            recoveredFactory.destroy();
        }
    }

    /**
     * Waits until RabbitMQ reports the expected number of ready messages.
     *
     * @param template RabbitTemplate connected to the test broker
     * @param queueName queue whose depth is observed
     * @param expectedDepth expected ready-message count
     * @return the observed ready-message count
     * @throws InterruptedException when the test thread is interrupted
     */
    private int awaitQueueDepth(
            RabbitTemplate template,
            String queueName,
            int expectedDepth) throws InterruptedException {
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
        int actualDepth = -1;
        while (System.nanoTime() < deadline) {
            actualDepth = template.execute(
                    channel -> channel.queueDeclarePassive(queueName).getMessageCount());
            if (actualDepth == expectedDepth) {
                return actualDepth;
            }
            Thread.sleep(25);
        }
        return actualDepth;
    }

    /**
     * Routes a rejected instance delivery to the durable dead-letter queue.
     */
    @Test
    void rejectedInstanceDeliveryIsRetainedInDeadLetterQueue() {
        CachingConnectionFactory connectionFactory =
                new CachingConnectionFactory(RABBITMQ.getHost(), RABBITMQ.getAmqpPort());
        connectionFactory.setUsername("test-user");
        connectionFactory.setPassword("test-password");

        try {
            RealtimeBrokerConfig config = new RealtimeBrokerConfig();
            RabbitAdmin admin = new RabbitAdmin(connectionFactory);
            FanoutExchange exchange = config.realtimeEventsExchange();
            DirectExchange deadLetterExchange = config.realtimeEventsDeadLetterExchange();
            Queue instanceQueue = config.createInstanceQueue("backend-dead-letter-test");
            Queue deadLetterQueue = config.realtimeEventsDeadLetterQueue();

            admin.declareExchange(exchange);
            admin.declareExchange(deadLetterExchange);
            String instanceQueueName = admin.declareQueue(instanceQueue);
            admin.declareQueue(deadLetterQueue);
            admin.declareBinding(config.realtimeEventsBinding(instanceQueue, exchange));
            admin.declareBinding(
                    config.realtimeEventsDeadLetterBinding(deadLetterQueue, deadLetterExchange));

            RabbitTemplate template = new RabbitTemplate(connectionFactory);
            String eventPayload = "{\"eventId\":\"event-failed\",\"eventType\":\"MESSAGE_CREATED\"}";
            template.convertAndSend(exchange.getName(), "", eventPayload);

            template.execute(channel -> {
                GetResponse delivery = channel.basicGet(instanceQueueName, false);
                assertNotNull(delivery);
                channel.basicReject(delivery.getEnvelope().getDeliveryTag(), false);
                return null;
            });

            assertEquals(eventPayload, template.receiveAndConvert(deadLetterQueue.getName(), 5_000));
        } finally {
            connectionFactory.destroy();
        }
    }

}
