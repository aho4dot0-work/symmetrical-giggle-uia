package com.app.chatapp.core.utils;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests ISO-8601 timestamp parsing across backend Instant fractional precisions.
 */
public class DateUtilsTest {

    /** Normalizes nanosecond precision without changing millisecond ordering. */
    @Test
    public void parseIsoNormalizesNineFractionalDigits() {
        long milliseconds = DateUtils.parseIso("2026-12-08T10:00:00.123Z");
        long nanoseconds = DateUtils.parseIso("2026-12-08T10:00:00.123456789Z");

        assertEquals(milliseconds, nanoseconds);
    }

    /** Supports timestamps with no fractional-second component. */
    @Test
    public void parseIsoSupportsWholeSeconds() {
        long wholeSecond = DateUtils.parseIso("2026-12-08T10:00:00Z");
        long explicitZeroMilliseconds = DateUtils.parseIso("2026-12-08T10:00:00.000Z");

        assertEquals(explicitZeroMilliseconds, wholeSecond);
    }

    /** Preserves the first three digits when the server emits microsecond precision. */
    @Test
    public void parseIsoNormalizesSixFractionalDigits() {
        long milliseconds = DateUtils.parseIso("2026-12-08T10:00:00.987Z");
        long microseconds = DateUtils.parseIso("2026-12-08T10:00:00.987654Z");

        assertEquals(milliseconds, microseconds);
    }
}
