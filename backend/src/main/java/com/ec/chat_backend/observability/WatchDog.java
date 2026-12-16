package com.ec.chat_backend.observability;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Persists Backend HTTP response observations as newline-delimited JSON files.
 *
 * <p>WatchDog is deliberately scoped to the Backend servlet pipeline. It does not
 * instrument Flutter or Android clients. Structured JSON response bodies are redacted
 * before persistence; binary responses are represented by byte count and digest.
 */
@Component
public class WatchDog {

    private static final Logger log = LoggerFactory.getLogger(WatchDog.class);
    private static final DateTimeFormatter ARCHIVE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssSSS'Z'", Locale.ROOT).withZone(ZoneOffset.UTC);
    private static final Pattern TEXT_SECRET_PATTERN = Pattern.compile(
            "(?i)(\"?(?:access[_-]?token|refresh[_-]?token|token|password|secret|authorization|otp|verification[_-]?code|reset[_-]?code|api[_-]?key)\"?\s*[:=]\s*)(\"[^\"]*\"|[^,\s&}]+)");

    private final WatchDogProperties properties;
    private final ObjectMapper objectMapper;
    private final Object writeLock = new Object();
    private final Set<String> redactedFields;
    private final String filename;
    private final Pattern archivePattern;
    private final Path activeFile;
    private final Rotation rotation;

    /**
     * Creates WatchDog, validates the configured rotation policy and prepares its directory.
     *
     * @param properties environment-bound WatchDog configuration
     * @param objectMapper application JSON mapper
     */
    public WatchDog(WatchDogProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        validateConfiguration();
        this.rotation = Rotation.parse(properties.getRotation());
        this.filename = resolveFilename(properties.getLogFilename(), properties.getInstanceId());
        this.archivePattern = Pattern.compile(Pattern.quote(filename) + "\\.\\d{8}T\\d{9}Z(?:\\.\\d+)?");
        this.activeFile = properties.getLogDirectory().resolve(filename);
        this.redactedFields = parseRedactedFields(properties.getRedactFields());
        if (properties.isEnabled()) {
            prepareDirectory();
        }
    }

    /** @return whether WatchDog file logging is enabled */
    public boolean isEnabled() {
        return properties.isEnabled();
    }

    /** @return maximum response-body bytes retained per event; zero means unlimited */
    long maxBodyBytes() {
        return properties.getMaxBodyBytes();
    }

    /**
     * Records the response after downstream servlet processing has completed.
     *
     * @param request original HTTP request
     * @param response response wrapper containing body metadata and retained bytes
     * @param durationNanos elapsed request duration in nanoseconds
     */
    public void logResponse(
            HttpServletRequest request,
            WatchDogResponseCaptureWrapper response,
            long durationNanos) {
        if (!properties.isEnabled()) {
            return;
        }

        try {
            ObjectNode event = objectMapper.createObjectNode();
            event.put("timestamp", Instant.now().toString());
            event.put("requestId", requestId(request));
            event.put("method", request.getMethod());
            event.put("path", request.getRequestURI());
            event.put("remoteAddress", request.getRemoteAddr());
            event.put("status", response.getStatus());
            event.put("durationMs", Math.max(0, durationNanos / 1_000_000L));
            event.put("contentType", response.getContentType() == null ? "" : response.getContentType());
            event.set("responseHeaders", responseHeaders(response));
            event.put("bodyBytes", response.getTotalBytes());
            event.put("bodyCapturedBytes", response.getCapturedBody().length);
            event.put("bodyTruncated", response.isTruncated());
            event.put("bodySha256", response.getBodySha256());
            event.put("asyncStarted", request.isAsyncStarted());

            byte[] capturedBody = response.getCapturedBody();
            if (!properties.isLogResponseBody()) {
                event.put("bodyOmittedReason", "disabled");
            } else if (!isTextual(response.getContentType()) && response.getTotalBytes() > 0) {
                event.put("bodyOmittedReason", "non-textual-content-type");
            } else if (response.isTruncated()) {
                event.put("bodyOmittedReason", "truncated");
            } else if (capturedBody.length == 0) {
                event.put("responseBody", "");
            } else {
                JsonNode sanitized = redactBody(capturedBody, response.getCharacterEncoding());
                if (sanitized == null) {
                    event.put("bodyOmittedReason", "unparseable-or-unstructured");
                } else {
                    event.set("responseBody", sanitized);
                }
            }

            appendEvent(event);
        } catch (Exception exception) {
            // Logging must never replace or fail the HTTP response.
            log.error("WatchDog could not persist an HTTP response event", exception);
        }
    }

    private void appendEvent(ObjectNode event) throws IOException {
        byte[] json = objectMapper.writeValueAsBytes(event);
        byte[] line = new byte[json.length + 1];
        System.arraycopy(json, 0, line, 0, json.length);
        line[line.length - 1] = (byte) '\n';

        synchronized (writeLock) {
            Instant now = Instant.now();
            if (Files.exists(activeFile, LinkOption.NOFOLLOW_LINKS)
                    && !Files.isRegularFile(activeFile, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("WatchDog active path must be a regular file");
            }
            rotateIfRequired(now, line.length);
            if (Files.notExists(activeFile, LinkOption.NOFOLLOW_LINKS)) {
                try {
                    Files.createFile(activeFile, PosixFilePermissions.asFileAttribute(Set.of(
                            PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE)));
                } catch (UnsupportedOperationException exception) {
                    Files.createFile(activeFile);
                }
            }
            applyPermissions(activeFile, Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
            try (FileChannel channel = FileChannel.open(
                    activeFile,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND,
                    LinkOption.NOFOLLOW_LINKS);
                    FileLock ignored = channel.lock()) {
                ByteBuffer buffer = ByteBuffer.wrap(line);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
            }
            cleanupOldArchives();
        }
    }

    private void rotateIfRequired(Instant now, long incomingBytes) throws IOException {
        if (!Files.exists(activeFile)) {
            return;
        }

        boolean timeLimitReached = !periodKey(Files.getLastModifiedTime(activeFile).toInstant())
                .equals(periodKey(now));
        boolean sizeLimitReached = properties.getMaxFileSizeBytes() > 0
                && Files.size(activeFile) + incomingBytes > properties.getMaxFileSizeBytes();

        if (timeLimitReached || sizeLimitReached) {
            String archiveName = filename + "." + ARCHIVE_TIMESTAMP.format(now);
            Path archive = properties.getLogDirectory().resolve(archiveName);
            int sequence = 1;
            while (Files.exists(archive)) {
                archive = properties.getLogDirectory().resolve(archiveName + "." + sequence++);
            }
            try {
                Files.move(activeFile, archive, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(activeFile, archive);
            }
        }
    }

    private void cleanupOldArchives() throws IOException {
        long maximum = properties.getMaxTotalSizeBytes();
        if (maximum <= 0) {
            return;
        }

        List<Path> archives = new ArrayList<>();
        long totalBytes = 0;
        try (var paths = Files.list(properties.getLogDirectory())) {
            for (Path path : paths.toList()) {
                String name = path.getFileName().toString();
                if (!name.equals(filename) && !archivePattern.matcher(name).matches()) {
                    continue;
                }
                if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                long size = Files.size(path);
                totalBytes += size;
                if (!path.equals(activeFile)) {
                    archives.add(path);
                }
            }
        }

        long threshold = percentage(maximum, properties.getCleanupThresholdPercent());
        if (totalBytes < threshold) {
            return;
        }

        long target = percentage(maximum, properties.getCleanupThresholdPercent() - 10);
        archives.sort(Comparator.comparing(this::lastModifiedSafely).thenComparing(Path::toString));
        for (Path archive : archives) {
            if (totalBytes <= target) {
                break;
            }
            long size = Files.size(archive);
            if (Files.deleteIfExists(archive)) {
                totalBytes -= size;
            }
        }

        if (totalBytes > maximum) {
            log.warn("WatchDog retention cap is exceeded by the active file; no active log was deleted.");
        }
    }

    private static long percentage(long total, int percent) {
        return total / 100 * percent + total % 100 * percent / 100;
    }

    private Instant lastModifiedSafely(Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (IOException exception) {
            return Instant.MAX;
        }
    }

    private String periodKey(Instant instant) {
        ZonedDateTime utc = instant.atZone(ZoneOffset.UTC);
        return switch (rotation) {
            case SIX_HOURS -> Long.toString(instant.getEpochSecond() / 21_600L);
            case TWELVE_HOURS -> Long.toString(instant.getEpochSecond() / 43_200L);
            case TWENTY_FOUR_HOURS -> Long.toString(instant.getEpochSecond() / 86_400L);
            case DAILY -> utc.toLocalDate().toString();
            case WEEKLY -> utc.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toLocalDate().toString();
            case YEARLY -> Integer.toString(utc.getYear());
        };
    }

    private ObjectNode responseHeaders(jakarta.servlet.http.HttpServletResponse response) {
        ObjectNode headers = objectMapper.createObjectNode();
        for (String name : response.getHeaderNames()) {
            if (isSensitiveHeader(name)) {
                headers.put(name, "[REDACTED]");
                continue;
            }
            Collection<String> values = response.getHeaders(name);
            if (values.size() == 1) {
                headers.put(name, redactPlainText(values.iterator().next()));
            } else {
                ArrayNode entries = objectMapper.createArrayNode();
                for (String value : values) {
                    entries.add(redactPlainText(value));
                }
                headers.set(name, entries);
            }
        }
        return headers;
    }

    private boolean isSensitiveHeader(String name) {
        String normalized = normalizeField(name);
        return redactedFields.contains(normalized)
                || Set.of(
                        "authorization",
                        "proxyauthorization",
                        "setcookie",
                        "setcookie2",
                        "wwwauthenticate",
                        "proxyauthenticate",
                        "authenticationinfo",
                        "xapikey",
                        "xcsrftoken",
                        "location")
                        .contains(normalized);
    }

    private JsonNode redactBody(byte[] bytes, String characterEncoding) {
        Charset charset;
        try {
            charset = characterEncoding == null ? StandardCharsets.UTF_8 : Charset.forName(characterEncoding);
        } catch (Exception exception) {
            charset = StandardCharsets.UTF_8;
        }
        String body = new String(bytes, charset);
        try {
            JsonNode parsed = objectMapper.readTree(body);
            // Only structured JSON is safe to redact by field name. Never persist an
            // unparseable or unstructured body as a fallback (it may contain credentials).
            return parsed != null && (parsed.isObject() || parsed.isArray()) ? redactJson(parsed) : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private JsonNode redactJson(JsonNode node) {
        if (node == null) {
            return objectMapper.getNodeFactory().nullNode();
        }
        if (node.isObject()) {
            ObjectNode sanitized = objectMapper.createObjectNode();
            for (var field : node.properties()) {
                if (redactedFields.contains(normalizeField(field.getKey()))) {
                    sanitized.put(field.getKey(), "[REDACTED]");
                } else {
                    sanitized.set(field.getKey(), redactJson(field.getValue()));
                }
            }
            return sanitized;
        }
        if (node.isArray()) {
            ArrayNode sanitized = objectMapper.createArrayNode();
            for (JsonNode item : node) {
                sanitized.add(redactJson(item));
            }
            return sanitized;
        }
        return node.deepCopy();
    }

    private String redactPlainText(String body) {
        return TEXT_SECRET_PATTERN.matcher(body).replaceAll("$1\"[REDACTED]\"");
    }

    private boolean isTextual(String contentType) {
        if (contentType == null) {
            return false;
        }
        String normalized = contentType.toLowerCase(Locale.ROOT);
        return normalized.startsWith("text/")
                || normalized.contains("application/json")
                || normalized.contains("+json")
                || normalized.contains("application/xml")
                || normalized.contains("+xml")
                || normalized.contains("application/x-www-form-urlencoded");
    }

    private String requestId(HttpServletRequest request) {
        String supplied = request.getHeader("X-Request-ID");
        if (supplied == null || supplied.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return supplied.length() > 128 ? supplied.substring(0, 128) : supplied;
    }

    private Set<String> parseRedactedFields(String configured) {
        Set<String> fields = new HashSet<>();
        for (String field : WatchDogProperties.DEFAULT_REDACT_FIELDS.split(",")) {
            fields.add(normalizeField(field));
        }
        if (configured != null) {
            for (String field : configured.split(",")) {
                if (!field.isBlank()) {
                    fields.add(normalizeField(field));
                }
            }
        }
        return Set.copyOf(fields);
    }

    private String normalizeField(String field) {
        return field.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private String resolveFilename(String configured, String instanceId) {
        if (configured == null || configured.isBlank()) {
            throw new IllegalArgumentException("app.watchdog.log-filename must not be blank");
        }
        String safeInstance = instanceId == null || instanceId.isBlank()
                ? "local"
                : instanceId.replaceAll("[^A-Za-z0-9._-]", "-");
        String resolved = configured.replace("{instance}", safeInstance);
        Path candidate = Path.of(resolved);
        if (candidate.getNameCount() != 1 || candidate.isAbsolute()
                || resolved.contains("/") || resolved.contains("\\")
                || resolved.equals(".") || resolved.equals("..")) {
            throw new IllegalArgumentException("app.watchdog.log-filename must be a plain filename");
        }
        return resolved;
    }

    private void validateConfiguration() {
        if (properties.getLogDirectory() == null) {
            throw new IllegalArgumentException("app.watchdog.log-directory must be configured");
        }
        if (properties.getMaxFileSizeBytes() < 0 || properties.getMaxTotalSizeBytes() < 0
                || properties.getMaxBodyBytes() < 0) {
            throw new IllegalArgumentException("WatchDog byte limits must not be negative");
        }
        if (properties.getCleanupThresholdPercent() < 50 || properties.getCleanupThresholdPercent() > 95) {
            throw new IllegalArgumentException("app.watchdog.cleanup-threshold-percent must be between 50 and 95");
        }
        if (properties.isEnabled()) {
            resolveFilename(properties.getLogFilename(), properties.getInstanceId());
            Rotation.parse(properties.getRotation());
        }
    }

    private void prepareDirectory() {
        try {
            boolean newDirectory = Files.notExists(properties.getLogDirectory(), LinkOption.NOFOLLOW_LINKS);
            Files.createDirectories(properties.getLogDirectory());
            if (newDirectory) {
                applyPermissions(properties.getLogDirectory(), Set.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.OWNER_EXECUTE));
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot create WatchDog log directory: " + properties.getLogDirectory(), exception);
        }
    }

    private void applyPermissions(Path path, Set<PosixFilePermission> permissions) {
        try {
            Files.setPosixFilePermissions(path, permissions);
        } catch (UnsupportedOperationException exception) {
            // Windows and some mounted filesystems do not expose POSIX permissions.
        } catch (IOException exception) {
            log.warn("Could not restrict WatchDog file permissions for {}", path, exception);
        }
    }

    private enum Rotation {
        SIX_HOURS,
        TWELVE_HOURS,
        TWENTY_FOUR_HOURS,
        DAILY,
        WEEKLY,
        YEARLY;

        static Rotation parse(String configured) {
            if (configured == null) {
                throw new IllegalArgumentException("app.watchdog.rotation must be configured");
            }
            String value = configured.toUpperCase(Locale.ROOT).replace("_", "").replace("-", "").trim();
            return switch (value) {
                case "6H", "6HOUR", "6HOURS", "SIXHOURS" -> SIX_HOURS;
                case "12H", "12HOUR", "12HOURS", "TWELVEHOURS" -> TWELVE_HOURS;
                case "24H", "24HOUR", "24HOURS", "TWENTYFOURHOURS" -> TWENTY_FOUR_HOURS;
                case "DAY", "DAILY" -> DAILY;
                case "WEEK", "WEEKLY" -> WEEKLY;
                case "YEAR", "YEARLY", "ANNUAL" -> YEARLY;
                default -> throw new IllegalArgumentException(
                        "Unsupported app.watchdog.rotation: " + configured
                                + ". Accepted values: 6H, 12H, 24H, DAILY, WEEKLY, YEARLY");
            };
        }
    }
}
