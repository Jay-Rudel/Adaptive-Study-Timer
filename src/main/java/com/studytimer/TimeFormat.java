package com.studytimer;

/** Formats a duration in milliseconds as HH:MM:SS. */
public final class TimeFormat {

    private TimeFormat() {
    }

    /**
     * Formats milliseconds as HH:MM:SS. Partial seconds are rounded up so a
     * fresh 1 hour timer shows 01:00:00 and 00:00:00 only appears at the end.
     * Hours grow past two digits if needed (e.g. 100:00:00).
     */
    public static String format(long millis) {
        if (millis < 0) {
            millis = 0;
        }
        long totalSeconds = (millis + 999) / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
