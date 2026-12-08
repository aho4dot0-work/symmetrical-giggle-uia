package com.ec.chat_backend.api.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Verifies that unexpected API failures expose only the configured diagnostic information.
 */
class GlobalExceptionHandlerTest {

    /**
     * Keeps stack-trace details out of the client response when diagnostics are disabled.
     */
    @Test
    void unexpectedErrorOmitsStackTraceWhenDetailsAreDisabled() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ReflectionTestUtils.setField(handler, "includeDetails", false);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/messages");

        ResponseEntity<ApiErrorResponse> response =
                handler.handleUnexpected(new IllegalStateException("sensitive internal detail"), request);

        assertEquals(500, response.getStatusCode().value());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        Map<String, String> details = body.getDetails();
        assertNotNull(details);
        assertFalse(details.containsKey("stackTrace"));
    }
}
