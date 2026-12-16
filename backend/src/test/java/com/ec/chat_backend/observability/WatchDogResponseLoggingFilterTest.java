package com.ec.chat_backend.observability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** Tests response preservation, sensitive-field redaction and file rotation. */
class WatchDogResponseLoggingFilterTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void logsTextResponseAndRedactsCredentialsWithoutChangingClientBody() throws Exception {
        WatchDogProperties properties = properties();
        WatchDog watchDog = new WatchDog(properties, new ObjectMapper());
        WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(watchDog);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/auth/status");
        request.addHeader("X-Request-ID", "request-test-01");
        MockHttpServletResponse response = new MockHttpServletResponse();
        String responseBody = """
                {"status":"ok","accessToken":"private-access","refreshToken":"private-refresh","profile":{"name":"Test"}}
                """;

        FilterChain chain = (servletRequest, servletResponse) -> {
            HttpServletResponse typedResponse = (HttpServletResponse) servletResponse;
            typedResponse.setContentType("application/json");
            typedResponse.setCharacterEncoding("UTF-8");
            typedResponse.setHeader("X-Trace-ID", "trace-safe-01");
            typedResponse.setHeader("Set-Cookie", "session=private-cookie");
            typedResponse.getWriter().write(responseBody);
        };

        filter.doFilter(request, response, chain);

        assertEquals(responseBody, response.getContentAsString());
        String log = Files.readString(temporaryDirectory.resolve("backend-watchdog-test-instance.jsonl"));
        assertTrue(log.contains("\"requestId\":\"request-test-01\""));
        assertTrue(log.contains("\"status\":200"));
        assertTrue(log.contains("[REDACTED]"));
        assertTrue(log.contains("X-Trace-ID"));
        assertTrue(log.contains("trace-safe-01"));
        assertFalse(log.contains("session=private-cookie"));
        assertFalse(log.contains("private-access"));
        assertFalse(log.contains("private-refresh"));
        assertTrue(log.contains("\"profile\""));
    }

    @Test
    void recordsBinaryResponseMetadataWithoutPersistingBinaryPayload() throws Exception {
        WatchDog watchDog = new WatchDog(properties(), new ObjectMapper());
        WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(watchDog);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/files/1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        byte[] payload = new byte[] {0, 1, 2, 3, 4};

        FilterChain chain = (servletRequest, servletResponse) -> {
            HttpServletResponse typedResponse = (HttpServletResponse) servletResponse;
            typedResponse.setContentType("application/octet-stream");
            typedResponse.getOutputStream().write(payload);
        };

        filter.doFilter(request, response, chain);

        assertEquals(5, response.getContentAsByteArray().length);
        String log = Files.readString(temporaryDirectory.resolve("backend-watchdog-test-instance.jsonl"));
        var event = new ObjectMapper().readTree(log);
        assertEquals("non-textual-content-type", event.path("bodyOmittedReason").asText());
        assertEquals(5, event.path("bodyBytes").asInt());
        assertFalse(event.has("responseBody"));
    }

    @Test
    void marksTextBodyTruncationWithoutTruncatingClientResponse() throws Exception {
        WatchDogProperties properties = properties();
        properties.setMaxBodyBytes(4);
        WatchDog watchDog = new WatchDog(properties, new ObjectMapper());
        WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(watchDog);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/status");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (servletRequest, servletResponse) -> {
            HttpServletResponse typedResponse = (HttpServletResponse) servletResponse;
            typedResponse.setContentType("text/plain");
            typedResponse.getWriter().write("abcdef");
        };

        filter.doFilter(request, response, chain);

        assertEquals("abcdef", response.getContentAsString());
        String log = Files.readString(temporaryDirectory.resolve("backend-watchdog-test-instance.jsonl"));
        var event = new ObjectMapper().readTree(log);
        assertEquals(6, event.path("bodyBytes").asInt());
        assertEquals(4, event.path("bodyCapturedBytes").asInt());
        assertTrue(event.path("bodyTruncated").asBoolean());
        assertEquals("truncated", event.path("bodyOmittedReason").asText());
        assertFalse(event.has("responseBody"));
    }

    @Test
    void rotatesActiveFileWhenConfiguredSizeIsExceeded() throws Exception {
        WatchDogProperties properties = properties();
        properties.setMaxFileSizeBytes(1);
        WatchDog watchDog = new WatchDog(properties, new ObjectMapper());
        WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(watchDog);

        for (int index = 0; index < 2; index++) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/health");
            MockHttpServletResponse response = new MockHttpServletResponse();
            FilterChain chain = (servletRequest, servletResponse) -> {
                HttpServletResponse typedResponse = (HttpServletResponse) servletResponse;
                typedResponse.setContentType("application/json");
                typedResponse.getWriter().write("{\"status\":\"UP\"}");
            };
            filter.doFilter(request, response, chain);
        }

        List<Path> files;
        try (var stream = Files.list(temporaryDirectory)) {
            files = stream.toList();
        }
        assertTrue(files.stream().anyMatch(path -> path.getFileName().toString()
                .startsWith("backend-watchdog-test-instance.jsonl.")));
        assertTrue(files.stream().anyMatch(path -> path.getFileName().toString()
                .equals("backend-watchdog-test-instance.jsonl")));
    }

    @Test
    void omitsMalformedBodiesAndKeepsMandatoryRedactionWithCustomFields() throws Exception {
        WatchDogProperties properties = properties();
        properties.setRedactFields("customSecret");
        WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(
                new WatchDog(properties, new ObjectMapper()));
        for (String body : List.of("{\"password\":\"never-log\",\"customSecret\":\"never-log\"}",
                "{\"password\":\"never-log")) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(new MockHttpServletRequest("GET", "/test"), response, (req, res) -> {
                res.setContentType("application/json");
                res.getWriter().write(body);
            });
            assertEquals(body, response.getContentAsString());
        }
        String log = Files.readString(temporaryDirectory.resolve("backend-watchdog-test-instance.jsonl"));
        assertFalse(log.contains("never-log"));
        assertTrue(log.contains("[REDACTED]"));
        assertTrue(log.contains("unparseable-or-unstructured"));
    }

    @Test
    void retentionDeletesOnlyOwnedArchivesOldestFirst() throws Exception {
        WatchDogProperties properties = properties();
        properties.setMaxTotalSizeBytes(4000);
        String filename = "backend-watchdog-test-instance.jsonl";
        Path oldest = temporaryDirectory.resolve(filename + ".20260101T000000000Z");
        Path newest = temporaryDirectory.resolve(filename + ".20260102T000000000Z");
        Path unrelated = temporaryDirectory.resolve(filename + ".backup");
        Files.writeString(oldest, "x".repeat(2200));
        Files.writeString(newest, "x".repeat(1400));
        Files.writeString(unrelated, "do not delete");
        Files.setLastModifiedTime(oldest, java.nio.file.attribute.FileTime.fromMillis(1000));
        Files.setLastModifiedTime(newest, java.nio.file.attribute.FileTime.fromMillis(2000));
        WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(
                new WatchDog(properties, new ObjectMapper()));
        filter.doFilter(new MockHttpServletRequest("GET", "/test"), new MockHttpServletResponse(),
                (req, res) -> { res.setContentType("application/json"); res.getWriter().write("{}"); });
        assertFalse(Files.exists(oldest));
        assertTrue(Files.exists(newest));
        assertTrue(Files.exists(unrelated));
        assertTrue(Files.exists(temporaryDirectory.resolve(filename)));
    }

    @Test
    void rotatesOnEverySupportedTimePolicyAfterAnElapsedPeriod() throws Exception {
        for (String rotation : List.of("6H", "12H", "24H", "DAILY", "WEEKLY", "YEARLY")) {
            WatchDogProperties properties = properties();
            properties.setLogDirectory(temporaryDirectory.resolve(rotation));
            properties.setRotation(rotation);
            WatchDogResponseLoggingFilter filter = new WatchDogResponseLoggingFilter(
                    new WatchDog(properties, new ObjectMapper()));
            Path active = properties.getLogDirectory().resolve("backend-watchdog-test-instance.jsonl");
            Files.writeString(active, "{}\n");
            Files.setLastModifiedTime(active, java.nio.file.attribute.FileTime.fromMillis(0));
            filter.doFilter(new MockHttpServletRequest("GET", "/test"), new MockHttpServletResponse(),
                    (req, res) -> { res.setContentType("application/json"); res.getWriter().write("{}"); });
            try (var files = Files.list(properties.getLogDirectory())) {
                assertEquals(2L, files.count(), rotation);
            }
        }
    }

    private WatchDogProperties properties() {
        WatchDogProperties properties = new WatchDogProperties();
        properties.setEnabled(true);
        properties.setLogDirectory(temporaryDirectory);
        properties.setLogFilename("backend-watchdog-{instance}.jsonl");
        properties.setInstanceId("test-instance");
        properties.setMaxFileSizeBytes(52_428_800L);
        properties.setMaxTotalSizeBytes(1_073_741_824L);
        properties.setCleanupThresholdPercent(80);
        properties.setRotation("DAILY");
        properties.setLogResponseBody(true);
        properties.setMaxBodyBytes(10_485_760L);
        properties.setRedactFields("password,accessToken,refreshToken,token,authorization,secret,otp");
        return properties;
    }
}
