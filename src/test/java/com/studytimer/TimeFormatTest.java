package com.studytimer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TimeFormatTest {

    @Test
    void zero() {
        assertEquals("00:00:00", TimeFormat.format(0));
    }

    @Test
    void negativeClampsToZero() {
        assertEquals("00:00:00", TimeFormat.format(-5000));
    }

    @Test
    void underAnHour() {
        assertEquals("00:25:00", TimeFormat.format(25 * 60_000L));
        assertEquals("00:01:05", TimeFormat.format(65_000));
    }

    @Test
    void overAnHour() {
        assertEquals("01:00:00", TimeFormat.format(3_600_000));
        assertEquals("02:30:15", TimeFormat.format((2 * 3600 + 30 * 60 + 15) * 1000L));
    }

    @Test
    void ninetyNinePlusHours() {
        assertEquals("99:59:59", TimeFormat.format((99 * 3600 + 59 * 60 + 59) * 1000L));
        assertEquals("100:00:00", TimeFormat.format(100 * 3_600_000L));
    }

    @Test
    void partialSecondsRoundUp() {
        assertEquals("00:00:01", TimeFormat.format(1));
        assertEquals("00:00:01", TimeFormat.format(999));
        assertEquals("00:00:02", TimeFormat.format(1001));
    }
}
