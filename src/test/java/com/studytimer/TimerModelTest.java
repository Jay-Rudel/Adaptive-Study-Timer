package com.studytimer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.studytimer.TimerModel.State;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TimerModelTest {

    private static final long MIN = 60_000;

    /** Manually advanced clock. */
    private long now;
    private TimerModel model;

    @BeforeEach
    void setUp() {
        now = 1_000_000;
        model = new TimerModel(() -> now, 60 * MIN);
    }

    private void advance(long ms) {
        now += ms;
    }

    @Test
    void startsIdleAtInitial() {
        assertEquals(State.IDLE, model.state());
        assertEquals(60 * MIN, model.remaining());
    }

    @Test
    void countsDownWhileRunning() {
        model.start();
        advance(10 * MIN);
        assertEquals(State.RUNNING, model.state());
        assertEquals(50 * MIN, model.remaining());
    }

    @Test
    void pauseFreezesTime() {
        model.start();
        advance(5 * MIN);
        model.pause();
        advance(30 * MIN);
        assertEquals(State.PAUSED, model.state());
        assertEquals(55 * MIN, model.remaining());

        model.start(); // resume
        advance(5 * MIN);
        assertEquals(50 * MIN, model.remaining());
    }

    @Test
    void finishesAtZero() {
        model.start();
        advance(60 * MIN);
        assertEquals(State.FINISHED, model.state());
        assertEquals(0, model.remaining());
        advance(MIN);
        assertEquals(0, model.remaining());
    }

    @Test
    void resetReturnsToInitial() {
        model.start();
        advance(20 * MIN);
        model.reset();
        assertEquals(State.IDLE, model.state());
        assertEquals(60 * MIN, model.remaining());
    }

    @Test
    void adjustWhileIdle() {
        model.adjust(5 * 60);
        assertEquals(65 * MIN, model.remaining());
        model.adjust(-1 * 60);
        assertEquals(64 * MIN, model.remaining());
        assertEquals(State.IDLE, model.state());
    }

    @Test
    void adjustWhileRunning() {
        model.start();
        advance(10 * MIN);
        model.adjust(5 * 60);
        assertEquals(55 * MIN, model.remaining());
        model.adjust(-1 * 60);
        assertEquals(54 * MIN, model.remaining());
        advance(4 * MIN);
        assertEquals(50 * MIN, model.remaining());
        assertEquals(State.RUNNING, model.state());
    }

    @Test
    void adjustWhilePaused() {
        model.start();
        advance(10 * MIN);
        model.pause();
        model.adjust(-5 * 60);
        advance(10 * MIN);
        assertEquals(45 * MIN, model.remaining());
        assertEquals(State.PAUSED, model.state());
    }

    @Test
    void removingTooMuchWhileRunningClampsAndFinishes() {
        model.start();
        advance(58 * MIN);
        model.adjust(-5 * 60);
        assertEquals(0, model.remaining());
        assertEquals(State.FINISHED, model.state());
    }

    @Test
    void removingTooMuchWhileIdleClampsToZero() {
        model.adjust(-120 * 60);
        assertEquals(0, model.remaining());
        model.start(); // nothing to run
        assertFalse(model.state() == State.RUNNING);
    }

    @Test
    void addingTimeAfterFinishReturnsToPaused() {
        model.start();
        advance(61 * MIN);
        assertEquals(State.FINISHED, model.state());
        model.adjust(5 * 60);
        assertEquals(State.PAUSED, model.state());
        assertEquals(5 * MIN, model.remaining());
        model.start();
        advance(MIN);
        assertEquals(4 * MIN, model.remaining());
    }

    @Test
    void removingTimeAfterFinishStaysFinished() {
        model.start();
        advance(61 * MIN);
        model.adjust(-60);
        assertEquals(State.FINISHED, model.state());
    }

    @Test
    void setInitialResetsToNewDuration() {
        assertTrue(model.setInitial(25 * MIN));
        assertEquals(25 * MIN, model.remaining());
        model.start();
        advance(10 * MIN);
        model.reset();
        assertEquals(25 * MIN, model.remaining());
    }

    @Test
    void setInitialIgnoredWhileRunning() {
        model.start();
        assertFalse(model.setInitial(5 * MIN));
        assertEquals(60 * MIN, model.initial());
        assertEquals(State.RUNNING, model.state());
    }

    @Test
    void fullSession() {
        model.setInitial(25 * MIN);
        model.start();
        advance(10 * MIN);
        model.pause();
        advance(3 * MIN); // break
        model.adjust(5 * 60);
        model.start();
        advance(19 * MIN);
        assertEquals(State.RUNNING, model.state());
        assertEquals(MIN, model.remaining());
        advance(MIN);
        assertEquals(State.FINISHED, model.state());
        model.reset();
        assertEquals(25 * MIN, model.remaining());
    }
}
