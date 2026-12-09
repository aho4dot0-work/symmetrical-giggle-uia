package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEvent;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimePayload;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.Connection;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.ObjectMapper;

/**
 * Verifies dead-letter inspection and replay against a real RabbitMQ broker.
 */
@Testcontainers(disabledWithoutDocker = true)
class RealtimeDeadLetterOperationsIntegrationTest {

    /** Isolated RabbitMQ broker for the dead-letter operations test. */
    @Container
    private static final RabbitMQContainer RABBITMQ =
            new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-management"))
                    .withAdminUser("operations-test-user")
                    .withAdminPassword("operations-test-password");

    /**
     * Confirms that a failed event can be inspected and replayed to its original instance queue.
     */
    @Test
    void replaysEventAfterListenerDispatchFailureAndRemovesItFromDeadLetterQueue() throws Exception {
        CachingConnectionFactory connectionFactory =
                new CachingConnectionFactory(RABBITMQ.getHost(), RABBITMQ.getAmqpPort());
        connectionFactory.setUsername("operations-test-user");
        connectionFactory.setPassword("operations-test-password");

        Connection consumerConnection = null;
        Channel consumerChannel = null;
        try {
            RealtimeBrokerConfig brokerConfig = new RealtimeBrokerConfig();
            RabbitAdmin admin = new RabbitAdmin(connectionFactory);
            FanoutExchange exchange = brokerConfig.realtimeEventsExchange();
            DirectExchange deadLetterExchange = brokerConfig.realtimeEventsDeadLetterExchange();
            Queue instanceQueue = brokerConfig.createInstanceQueue("backend-operations-test");
            Queue deadLetterQueue = brokerConfig.realtimeEventsDeadLetterQueue();

            admin.declareExchange(exchange);
            admin.declareExchange(deadLetterExchange);
            String instanceQueueName = admin.declareQueue(instanceQueue);
            assertEquals(instanceQueueName, instanceQueue.getName());
            admin.declareQueue(deadLetterQueue);
            admin.declareBinding(brokerConfig.realtimeEventsBinding(instanceQueue, exchange));
            admin.declareBinding(
                    brokerConfig.realtimeEventsDeadLetterBinding(deadLetterQueue, deadLetterExchange));

            RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
            String serializedEvent = "{\"eventId\":\"event-operations-1\"}";
            CountDownLatch firstDeliveryRejected = new CountDownLatch(1);
            CountDownLatch replayDeliveryAccepted = new CountDownLatch(1);
            AtomicInteger dispatchAttempts = new AtomicInteger();
            AtomicReference<byte[]> replayedBody = new AtomicReference<>();
            AtomicReference<AMQP.BasicProperties> replayedProperties = new AtomicReference<>();
            ObjectMapper objectMapper = mock(ObjectMapper.class);
            MessageRepository messageRepository = mock(MessageRepository.class);
            Message currentMessage = Message.builder()
                    .id("message-operations-1")
                    .conversationId("conversation-operations-1")
                    .senderId("sender-operations-1")
                    .content("A message retained for replay")
                    .clientMessageId("client-message-operations-1")
                    .status(MessageStatus.SENT)
                    .createdAt(Instant.parse("2026-12-09T02:00:00Z"))
                    .version(0)
                    .attachments(List.of())
                    .build();
            MessageRealtimeEvent event = new MessageRealtimeEvent(
                    "event-operations-1",
                    "MESSAGE_CREATED",
                    Instant.parse("2026-12-09T02:00:01Z"),
                    "conversation-operations-1",
                    1,
                    MessageRealtimePayload.from(currentMessage));
            when(objectMapper.readValue(any(byte[].class), eq(MessageRealtimeEvent.class)))
                    .thenReturn(event);
            when(objectMapper.readValue(any(String.class), eq(MessageRealtimeEvent.class)))
                    .thenReturn(event);
            when(messageRepository.findById("message-operations-1"))
                    .thenReturn(Optional.of(currentMessage));

            ConversationWebSocketHandler webSocketHandler =
                    mock(ConversationWebSocketHandler.class);
            doAnswer(invocation -> {
                if (dispatchAttempts.incrementAndGet() == 1) {
                    throw new IllegalStateException("Simulated transient WebSocket dispatch failure");
                }
                return null;
            }).when(webSocketHandler).onMessageEvent(any(MessageRealtimeEvent.class));
            RealtimeBrokerEventListener eventListener =
                    new RealtimeBrokerEventListener(objectMapper, webSocketHandler);

            consumerConnection = connectionFactory.createConnection();
            consumerChannel = consumerConnection.createChannel(false);
            Channel activeConsumerChannel = consumerChannel;
            consumerChannel.basicConsume(
                    instanceQueueName,
                    false,
                    new DefaultConsumer(consumerChannel) {
                        @Override
                        public void handleDelivery(
                                String consumerTag,
                                Envelope envelope,
                                AMQP.BasicProperties properties,
                                byte[] body) throws java.io.IOException {
                            try {
                                eventListener.onRealtimeEvent(new String(body, StandardCharsets.UTF_8));
                                replayedBody.set(body);
                                replayedProperties.set(properties);
                                activeConsumerChannel.basicAck(envelope.getDeliveryTag(), false);
                                replayDeliveryAccepted.countDown();
                            } catch (RuntimeException exception) {
                                activeConsumerChannel.basicReject(envelope.getDeliveryTag(), false);
                                firstDeliveryRejected.countDown();
                            }
                        }
                    });
            rabbitTemplate.convertAndSend(exchange.getName(), "", serializedEvent);
            assertTrue(firstDeliveryRejected.await(5, TimeUnit.SECONDS));
            assertEquals(1, awaitQueueDepth(rabbitTemplate, deadLetterQueue.getName(), 1));

            RealtimeDeadLetterOperationsService operationsService =
                    new RealtimeDeadLetterOperationsService(
                            rabbitTemplate,
                            objectMapper,
                            messageRepository,
                            deadLetterQueue,
                            instanceQueue);

            RealtimeDeadLetterOperationsService.DeadLetterPreview preview =
                    operationsService.peek().orElseThrow();
            assertEquals("event-operations-1", preview.eventId());
            assertEquals(instanceQueueName, preview.originalQueue());
            assertEquals("MATCH", preview.stateAssessment());

            RealtimeDeadLetterOperationsService.ReplayResult replay;
            try {
                replay = operationsService.replay("event-operations-1");
            } catch (RuntimeException exception) {
                throw new AssertionError(
                        "The confirmed replay failed: " + exception.getMessage()
                                + "; cause: " + exception.getCause(),
                        exception);
            }
            assertEquals("event-operations-1", replay.eventId());
            assertEquals(instanceQueueName, replay.targetQueue());
            assertEquals(1, replay.replayCount());

            assertTrue(replayDeliveryAccepted.await(5, TimeUnit.SECONDS));
            assertArrayEquals(
                    serializedEvent.getBytes(StandardCharsets.UTF_8),
                    replayedBody.get());
            assertEquals(2, dispatchAttempts.get());
            assertNotNull(replayedProperties.get());
            assertEquals(1, replayedProperties.get().getHeaders().get("x-replay-count"));

            assertEquals(0, awaitQueueDepth(rabbitTemplate, deadLetterQueue.getName(), 0));
        } finally {
            if (consumerChannel != null && consumerChannel.isOpen()) {
                consumerChannel.close();
            }
            if (consumerConnection != null) {
                consumerConnection.close();
            }
            connectionFactory.destroy();
        }
    }

    /**
     * Waits for the broker to expose the expected ready-message count.
     *
     * @param rabbitTemplate template connected to the test broker
     * @param queueName queue whose ready-message count is observed
     * @param expectedCount expected number of ready messages
     * @return the final ready-message count
     * @throws InterruptedException when the test thread is interrupted
     */
    private int awaitQueueDepth(RabbitTemplate rabbitTemplate, String queueName, int expectedCount)
            throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        int currentCount = -1;
        while (System.nanoTime() < deadline) {
            currentCount = rabbitTemplate.execute(channel ->
                    channel.queueDeclarePassive(queueName).getMessageCount());
            if (currentCount == expectedCount) {
                return currentCount;
            }
            TimeUnit.MILLISECONDS.sleep(25);
        }
        return currentCount;
    }

}
