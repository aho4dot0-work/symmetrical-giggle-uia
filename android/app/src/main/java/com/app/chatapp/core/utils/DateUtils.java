package com.app.chatapp.core.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtils {
    private static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    private static final String ISO_FORMAT_MICRO = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'";

    public static long parseIso(String isoString) {
        if (isoString == null || isoString.isEmpty()) return System.currentTimeMillis();
        
        // Try multiple common formats if needed, or use java.time if desugaring is on
        // For baseline, we handle the microsecond format seen in logcat
        SimpleDateFormat sdf = new SimpleDateFormat(isoString.length() > 24 ? ISO_FORMAT_MICRO : ISO_FORMAT, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            Date date = sdf.parse(isoString);
            return date != null ? date.getTime() : System.currentTimeMillis();
        } catch (ParseException e) {
            // Fallback for simple date or error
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
