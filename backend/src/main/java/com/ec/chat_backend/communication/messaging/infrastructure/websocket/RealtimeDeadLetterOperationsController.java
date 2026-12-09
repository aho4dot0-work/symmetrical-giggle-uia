package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Principal;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Exposes authenticated operations for monitoring and replaying failed real-time events.
 *
 * <p>Every request requires both a valid Backend access token and the dedicated
 * operations token. The operations routes are created only when explicitly enabled.
 */
@RestController
@RequestMapping("/api/v1/operations/realtime/dead-letter")
@ConditionalOnProperty(prefix = "app.realtime.broker", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "app.realtime.dlq", name = "operations-enabled", havingValue = "true")
public class RealtimeDeadLetterOperationsController {

    /** Minimum length for the dedicated operations credential in UTF-8 bytes. */
    private static final int MIN_OPERATIONS_TOKEN_BYTES = 32;

    /** Logger for audited operator actions. */
    private static final Logger log =
            LoggerFactory.getLogger(RealtimeDeadLetterOperationsController.class);

    /** Queue inspection and replay operations. */
    private final RealtimeDeadLetterOperationsService operationsService;

    /** UTF-8 operations token retained for constant-time comparison. */
    private final byte[] operationsToken;

    /**
     * Creates the controller and validates its operations credential.
     *
     * @param operationsService DLQ operations service
     * @param configuredToken secret supplied by the deployment environment
     */
    public RealtimeDeadLetterOperationsController(
            RealtimeDeadLetterOperationsService operationsService,
            @Value("${app.realtime.dlq.operations-token:}") String configuredToken) {
        byte[] tokenBytes = configuredToken == null
                ? new byte[0]
                : configuredToken.getBytes(StandardCharsets.UTF_8);
        if (tokenBytes.length < MIN_OPERATIONS_TOKEN_BYTES) {
            throw new IllegalStateException(
                    "APP_REALTIME_DLQ_OPERATIONS_TOKEN must contain at least 32 UTF-8 bytes when DLQ operations are enabled");
        }
        this.operationsService = operationsService;
        this.operationsToken = tokenBytes;
    }

    /**
     * Returns the current dead-letter queue depth and this instance's queue identity.
     *
     * @param suppliedToken operations credential
     * @return queue depth and consumer metadata
     */
    @GetMapping
    public RealtimeDeadLetterOperationsService.DeadLetterQueueStatus status(
            @RequestHeader(value = "X-Operations-Token", required = false) String suppliedToken) {
        authorize(suppliedToken);
        try {
            return operationsService.status();
        } catch (AmqpException exception) {
            throw brokerUnavailable(exception);
        }
    }

    /**
     * Inspects the oldest retained event without removing it from the queue.
     *
     * @param suppliedToken operations credential
     * @return event metadata, or HTTP 204 when the queue is empty
     */
    @GetMapping("/peek")
    public ResponseEntity<RealtimeDeadLetterOperationsService.DeadLetterPreview> peek(
            @RequestHeader(value = "X-Operations-Token", required = false) String suppliedToken) {
        authorize(suppliedToken);
        try {
            Optional<RealtimeDeadLetterOperationsService.DeadLetterPreview> preview =
                    operationsService.peek();
            return preview.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (AmqpException exception) {
            throw brokerUnavailable(exception);
        }
    }

    /**
     * Replays the head event after the operator confirms its event ID.
     *
     * @param suppliedToken operations credential
     * @param request replay request containing the inspected event ID
     * @param principal authenticated operator identity
     * @return confirmed replay details
     */
    @PostMapping("/replay")
    public RealtimeDeadLetterOperationsService.ReplayResult replay(
            @RequestHeader(value = "X-Operations-Token", required = false) String suppliedToken,
            @Valid @RequestBody ReplayRequest request,
            Principal principal) {
        authorize(suppliedToken);
        try {
            RealtimeDeadLetterOperationsService.ReplayResult result =
                    operationsService.replay(request.eventId());
            String operator = principal == null ? "unknown" : principal.getName();
            log.warn(
                    "Replayed real-time event {} to original queue {} by operator {}",
                    result.eventId(),
                    result.targetQueue(),
                    operator);
            return result;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage(),
                    exception);
        } catch (AmqpException exception) {
            if (hasOperationRejection(exception)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        operationRejectionMessage(exception),
                        exception);
            }
            throw brokerUnavailable(exception);
        }
    }

    /**
     * Checks the dedicated operations credential without revealing its value.
     *
     * @param suppliedToken credential supplied in the request header
     */
    private void authorize(String suppliedToken) {
        if (suppliedToken == null
                || !MessageDigest.isEqual(
                        operationsToken,
                        suppliedToken.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "A valid operations token is required");
        }
    }

    /**
     * Converts a broker connection failure into a service-unavailable response.
     *
     * @param exception broker failure
     * @return HTTP 503 exception
     */
    private ResponseStatusException brokerUnavailable(AmqpException exception) {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "RabbitMQ is unavailable for dead-letter operations",
                exception);
    }

    /**
     * Detects validation failures wrapped by RabbitTemplate's exception translator.
     *
     * @param exception translated broker exception
     * @return true when the original cause rejected the requested operation
     */
    private boolean hasOperationRejection(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof IllegalArgumentException || current instanceof IllegalStateException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * Extracts the message from the first validation failure in the broker exception chain.
     *
     * @param exception translated broker exception
     * @return safe validation message for the operator response
     */
    private String operationRejectionMessage(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof IllegalArgumentException || current instanceof IllegalStateException) {
                return current.getMessage();
            }
            current = current.getCause();
        }
        return "The requested replay operation was rejected";
    }

    /** Request body for an explicitly confirmed replay operation. */
    public record ReplayRequest(@NotBlank String eventId) {
    }
}
