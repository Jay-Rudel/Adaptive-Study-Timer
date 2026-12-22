package com.studytimer;

/**
 * Plain entry point for the jar / packaged app. Launching a JavaFX
 * Application subclass directly from the classpath fails without
 * module-info, so this class delegates to it.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        TimerApp.main(args);
    }
}
