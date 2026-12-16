package com.ec.chat_backend.observability;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * External configuration for Backend HTTP response logging and file retention.
 *
 * <p>All paths and limits apply only to the Backend process. A zero body limit
 * means unlimited capture; a zero file-size or total-size limit disables that
 * corresponding rotation or retention limit.
 */
@Component
@ConfigurationProperties(prefix = "app.watchdog")
public class WatchDogProperties {

    /** Enables or disables WatchDog file logging. */
    private boolean enabled = true;

    /** Directory in which active and archived JSONL files are stored. */
    private Path logDirectory = Path.of("logs/watchdog");

    /** Active log filename; the optional {@code {instance}} token is replaced at startup. */
    private String logFilename = "backend-watchdog-{instance}.jsonl";

    /** Stable identifier used to separate concurrent Backend instances. */
    private String instanceId = "local";

    /** Maximum size of the active file before size-based rotation, in bytes. */
    private long maxFileSizeBytes = 52_428_800L;

    /** Maximum combined size of active and archived files, in bytes; zero disables cleanup. */
    private long maxTotalSizeBytes = 1_073_741_824L;

    /** Percentage of the retention cap at which oldest archives are removed. */
    private int cleanupThresholdPercent = 80;

    /** Rotation schedule: 6H, 12H, 24H, DAILY, WEEKLY or YEARLY. */
    private String rotation = "DAILY";

    /** Controls whether textual response bodies are stored in the log. */
    private boolean logResponseBody = true;

    /** Maximum response-body bytes stored per event; zero means unlimited. */
    private long maxBodyBytes = 10_485_760L;

    /** Comma-separated response field names that must be redacted before persistence. */
    static final String DEFAULT_REDACT_FIELDS =
            "password,passwordHash,accessToken,refreshToken,refreshTokenHash,token,authorization,secret,secretKey,privateKey,otp,otpCode,verificationCode,verificationToken,resetCode,apiKey,cookie,credential,firebaseToken";

    private String redactFields = DEFAULT_REDACT_FIELDS;

    /** @return whether WatchDog file logging is enabled */
    public boolean isEnabled() {
        return enabled;
    }

    /** @param enabled whether WatchDog file logging is enabled */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** @return the active and archive directory */
    public Path getLogDirectory() {
        return logDirectory;
    }

    /** @param logDirectory directory used for WatchDog log files */
    public void setLogDirectory(Path logDirectory) {
        this.logDirectory = logDirectory;
    }

    /** @return configured active log filename */
    public String getLogFilename() {
        return logFilename;
    }

    /** @param logFilename plain active filename; supports the {@code {instance}} token */
    public void setLogFilename(String logFilename) {
        this.logFilename = logFilename;
    }

    /** @return stable Backend instance identifier */
    public String getInstanceId() {
        return instanceId;
    }

    /** @param instanceId stable Backend instance identifier */
    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    /** @return maximum active file size in bytes */
    public long getMaxFileSizeBytes() {
        return maxFileSizeBytes;
    }

    /** @param maxFileSizeBytes maximum active file size in bytes */
    public void setMaxFileSizeBytes(long maxFileSizeBytes) {
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    /** @return maximum combined active and archive size in bytes */
    public long getMaxTotalSizeBytes() {
        return maxTotalSizeBytes;
    }

    /** @param maxTotalSizeBytes maximum combined active and archive size in bytes */
    public void setMaxTotalSizeBytes(long maxTotalSizeBytes) {
        this.maxTotalSizeBytes = maxTotalSizeBytes;
    }

    /** @return cleanup threshold percentage */
    public int getCleanupThresholdPercent() {
        return cleanupThresholdPercent;
    }

    /** @param cleanupThresholdPercent cleanup threshold percentage */
    public void setCleanupThresholdPercent(int cleanupThresholdPercent) {
        this.cleanupThresholdPercent = cleanupThresholdPercent;
    }

    /** @return configured rotation schedule */
    public String getRotation() {
        return rotation;
    }

    /** @param rotation configured rotation schedule */
    public void setRotation(String rotation) {
        this.rotation = rotation;
    }

    /** @return whether textual response bodies are persisted */
    public boolean isLogResponseBody() {
        return logResponseBody;
    }

    /** @param logResponseBody whether textual response bodies are persisted */
    public void setLogResponseBody(boolean logResponseBody) {
        this.logResponseBody = logResponseBody;
    }

    /** @return maximum response-body bytes stored per event; zero means unlimited */
    public long getMaxBodyBytes() {
        return maxBodyBytes;
    }

    /** @param maxBodyBytes maximum response-body bytes stored per event; zero means unlimited */
    public void setMaxBodyBytes(long maxBodyBytes) {
        this.maxBodyBytes = maxBodyBytes;
    }

    /** @return comma-separated sensitive response field names */
    public String getRedactFields() {
        return redactFields;
    }

    /** @param redactFields comma-separated sensitive response field names */
    public void setRedactFields(String redactFields) {
        this.redactFields = redactFields;
    }
}
