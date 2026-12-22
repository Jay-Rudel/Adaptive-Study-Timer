package com.studytimer;

import java.util.OptionalInt;
import java.util.regex.Pattern;

/** Parses user-typed minute amounts for the custom add/remove field and the start time field. */
public final class AmountParser {

    /** Largest amount accepted in one go (about 1 week), to keep math and display sane. */
    public static final int MAX_MINUTES = 9999;

    private static final Pattern SIGNED_MINUTES = Pattern.compile("[+-]?\\d{1,4}");
    private static final Pattern PLAIN_MINUTES = Pattern.compile("\\d{1,4}");
    private static final Pattern HOURS_MINUTES = Pattern.compile("(\\d{1,3}):(\\d{2})");

    private AmountParser() {
    }

    /**
     * Parses a signed whole-minute adjustment such as "3", "-3" or "+10".
     * Returns empty for blank, non-numeric, decimal, zero or oversized input.
     */
    public static OptionalInt parseAdjustment(String text) {
        if (text == null) {
            return OptionalInt.empty();
        }
        String s = text.trim();
        if (!SIGNED_MINUTES.matcher(s).matches()) {
            return OptionalInt.empty();
        }
        int value = Integer.parseInt(s); // handles leading '+' and '-'
        if (value == 0) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(value);
    }

    /**
     * Parses a start time as either whole minutes ("25") or hours:minutes ("1:30").
     * Returns total minutes, or empty if invalid or zero.
     */
    public static OptionalInt parseStartMinutes(String text) {
        if (text == null) {
            return OptionalInt.empty();
        }
        String s = text.trim();
        int total;
        if (PLAIN_MINUTES.matcher(s).matches()) {
            total = Integer.parseInt(s);
        } else {
            var m = HOURS_MINUTES.matcher(s);
            if (!m.matches()) {
                return OptionalInt.empty();
            }
            int hours = Integer.parseInt(m.group(1));
            int minutes = Integer.parseInt(m.group(2));
            if (minutes > 59) {
                return OptionalInt.empty();
            }
            total = hours * 60 + minutes;
        }
        if (total <= 0 || total > MAX_MINUTES) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(total);
    }
}
