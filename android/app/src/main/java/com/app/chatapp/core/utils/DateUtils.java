package com.app.chatapp.core.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtils {
    private static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    /**
     * Parses an ISO-8601 UTC timestamp while normalizing fractional precision to milliseconds.
     *
     * <p>Backend Instant values may contain zero, three, six, or nine fractional
     * digits. SimpleDateFormat's millisecond field is not a nanosecond parser,
     * so the fraction is normalized before parsing.
     *
     * @param isoString ISO-8601 timestamp ending in Z
     * @return epoch milliseconds, or the current time when parsing fails
     */
    public static long parseIso(String isoString) {
        if (isoString == null || isoString.isEmpty()) return System.currentTimeMillis();
        String normalized = isoString.trim();
        if (!normalized.endsWith("Z")) return System.currentTimeMillis();
        int timeSeparator = normalized.indexOf('T');
        if (timeSeparator < 0) return System.currentTimeMillis();
        int fractionSeparator = normalized.indexOf('.', timeSeparator);
        if (fractionSeparator < 0) {
            normalized = normalized.substring(0, normalized.length() - 1) + ".000Z";
        } else {
            String fraction = normalized.substring(fractionSeparator + 1, normalized.length() - 1);
            if (fraction.isEmpty() || !fraction.matches("[0-9]+")) return System.currentTimeMillis();
            String milliseconds = (fraction + "000").substring(0, 3);
            normalized = normalized.substring(0, fractionSeparator + 1) + milliseconds + "Z";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(ISO_FORMAT, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        sdf.setLenient(false);
        try {
            Date date = sdf.parse(normalized);
            return date != null ? date.getTime() : System.currentTimeMillis();
        } catch (ParseException e) {
            return System.currentTimeMillis();
        }
    }
    public static String toIso(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat(ISO_FORMAT, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date(timestamp));
    }

    public static String formatHumanReadable(String isoString) {
        if (isoString == null || isoString.isEmpty()) return "";
        long timestamp = parseIso(isoString);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String formatHumanReadableWithDay(String isoString) {
        if (isoString == null || isoString.isEmpty()) return "";
        long timestamp = parseIso(isoString);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMM yyyy • HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
