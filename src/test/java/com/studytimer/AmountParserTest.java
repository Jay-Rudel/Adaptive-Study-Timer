package com.studytimer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class AmountParserTest {

    @ParameterizedTest
    @CsvSource({"3,3", "-3,-3", "+3,3", "'  7  ',7", "' -12 ',-12", "9999,9999", "-9999,-9999", "007,7"})
    void validAdjustments(String input, int expected) {
        assertEquals(OptionalInt.of(expected), AmountParser.parseAdjustment(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "abc", "3.5", "-1.0", "0", "-0", "+", "-", "--3", "3 4", "10000", "1:30"})
    void invalidAdjustments(String input) {
        assertTrue(AmountParser.parseAdjustment(input).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"25,25", "60,60", "1:30,90", "0:45,45", "2:00,120", "' 10 ',10"})
    void validStartTimes(String input, int expected) {
        assertEquals(OptionalInt.of(expected), AmountParser.parseStartMinutes(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"0", "0:00", "-5", "+5", "1:60", "1:5", "abc", "2.5", "10000", "200:00"})
    void invalidStartTimes(String input) {
        assertTrue(AmountParser.parseStartMinutes(input).isEmpty());
    }
}
