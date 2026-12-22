package com.studytimer;

import java.util.function.LongSupplier;

/**
 * Countdown state machine with no UI dependencies.
 *
 * While running, remaining time is derived from an end timestamp, so the
 * countdown does not drift no matter how often the UI polls it.
 */
public final class TimerModel {

    public enum State { IDLE, RUNNING, PAUSED, FINISHED }

    private final LongSupplier clock;
    private long initialMs;
    private long remainingMs; // valid when not RUNNING
    private long endAtMs;     // valid when RUNNING
    private State state = State.IDLE;

    /** @param clock current time in milliseconds (e.g. System::currentTimeMillis) */
    public TimerModel(LongSupplier clock, long initialMs) {
        this.clock = clock;
        this.initialMs = Math.max(0, initialMs);
        this.remainingMs = this.initialMs;
    }

    /** Current state, after checking whether a running timer has hit zero. */
    public State state() {
        update();
        return state;
    }

    /** Remaining time in milliseconds, never negative. */
    public long remaining() {
        update();
        return state == State.RUNNING ? endAtMs - clock.getAsLong() : remainingMs;
    }

    public long initial() {
        return initialMs;
    }

    /** Starts or resumes. Does nothing if already running, finished, or at zero. */
    public void start() {
        update();
        if ((state == State.IDLE || state == State.PAUSED) && remainingMs > 0) {
            endAtMs = clock.getAsLong() + remainingMs;
            state = State.RUNNING;
        }
    }

    /** Pauses a running timer, freezing the remaining time. */
    public void pause() {
        update();
        if (state == State.RUNNING) {
            remainingMs = Math.max(0, endAtMs - clock.getAsLong());
            state = State.PAUSED;
        }
    }

    /** Goes back to the initial duration and stops. */
    public void reset() {
        remainingMs = initialMs;
        state = State.IDLE;
    }

    /**
     * Sets a new starting duration and resets to it. Ignored while running.
     * @return true if applied
     */
    public boolean setInitial(long ms) {
        update();
        if (state == State.RUNNING) {
            return false;
        }
        initialMs = Math.max(0, ms);
        reset();
        return true;
    }

    /**
     * Adds (positive) or removes (negative) time, clamping at zero.
     * A running timer pushed to zero finishes. Adding time to a finished
     * timer brings it back to PAUSED so it can be resumed.
     */
    public void adjust(long deltaSeconds) {
        update();
        long deltaMs = deltaSeconds * 1000;
        if (state == State.RUNNING) {
            long now = clock.getAsLong();
            long newRemaining = Math.max(0, endAtMs - now + deltaMs);
            if (newRemaining == 0) {
                remainingMs = 0;
                state = State.FINISHED;
            } else {
                endAtMs = now + newRemaining;
            }
            return;
        }
        remainingMs = Math.max(0, remainingMs + deltaMs);
        if (state == State.FINISHED && remainingMs > 0) {
            state = State.PAUSED;
        }
    }

    /** Moves a running timer to FINISHED once its end time has passed. */
    private void update() {
        if (state == State.RUNNING && clock.getAsLong() >= endAtMs) {
            remainingMs = 0;
            state = State.FINISHED;
        }
    }
}
