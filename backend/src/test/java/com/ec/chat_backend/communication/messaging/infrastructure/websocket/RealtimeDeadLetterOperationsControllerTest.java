package com.ec.chat_backend.communication.messaging.infrastructure.websocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Tests the additional operations credential protecting dead-letter endpoints.
 */
class RealtimeDeadLetterOperationsControllerTest {

    /** Dedicated token used by the isolated controller tests. */
    private static final String OPERATIONS_TOKEN = "0123456789abcdef0123456789abcdef";

    /** Mocked DLQ operations service. */
    private RealtimeDeadLetterOperationsService operationsService;

    /** Controller under test. */
    private RealtimeDeadLetterOperationsController controller;

    /**
     * Creates the controller with a valid 32-byte test credential.
     */
    @BeforeEach
    void setUp() {
        operationsService = mock(RealtimeDeadLetterOperationsService.class);
        controller = new RealtimeDeadLetterOperationsController(
                operationsService,
                OPERATIONS_TOKEN);
    }

    /**
     * Rejects requests that omit the dedicated operations credential.
     */
    @Test
    void rejectsMissingOperationsToken() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.status(null));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(operationsService, never()).status();
    }

    /**
     * Rejects credentials that do not match the configured token.
     */
    @Test
    void rejectsIncorrectOperationsToken() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.status("incorrect-token"));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(operationsService, never()).status();
    }

    /**
     * Requires a sufficiently long token when the operations controller is enabled.
     */
    @Test
    void rejectsWeakConfiguredOperationsToken() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new RealtimeDeadLetterOperationsController(
                        operationsService,
                        "short-token"));

        org.junit.jupiter.api.Assertions.assertTrue(
                exception.getMessage().contains("at least 32 UTF-8 bytes"));
    }

    /**
     * Allows an operator with the configured token to inspect queue status.
     */
    @Test
    void acceptsConfiguredOperationsToken() {
        RealtimeDeadLetterOperationsService.DeadLetterQueueStatus expected =
                new RealtimeDeadLetterOperationsService.DeadLetterQueueStatus(
                        "chat.realtime.events.dead",
                        2,
                        0,
                        "amq.gen-instance-1");
        when(operationsService.status()).thenReturn(expected);

        RealtimeDeadLetterOperationsService.DeadLetterQueueStatus result =
                controller.status(OPERATIONS_TOKEN);

        assertEquals(expected, result);
        verify(operationsService).status();
    }

    /**
     * Converts a replay precondition failure into a conflict response.
     */
    @Test
    void reportsReplayPreconditionFailureAsConflict() {
        when(operationsService.replay("event-1"))
                .thenThrow(new IllegalStateException("The event is stale"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.replay(
                        OPERATIONS_TOKEN,
                        new RealtimeDeadLetterOperationsController.ReplayRequest("event-1"),
                        () -> "operator-1"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(operationsService).replay("event-1");
    }
}
