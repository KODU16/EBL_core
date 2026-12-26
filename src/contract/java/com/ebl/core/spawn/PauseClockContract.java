package com.ebl.core.spawn;

/** Checks countdown behavior using only the clock class; never loads Minecraft or a mod JAR. */
public final class PauseClockContract {
    public static void main(String[] args) {
        equal(100, PauseClock.time(100, false, 0, 0), "initial clock");
        equal(100, PauseClock.time(500, true, 0, 100), "protection freezes");
        equal(50, 150 + PauseClock.offset(500, true, 0, 100) - 500, "spawn delay freezes");
        long savedAt = 100, savedAccumulated = 0;
        equal(100, PauseClock.time(1200, true, savedAccumulated, savedAt), "restored paused state");
        long accumulated = PauseClock.offset(500, true, 0, 100);
        equal(100, PauseClock.time(500, false, accumulated, 100), "resume without time jump");
        equal(125, PauseClock.time(525, false, accumulated, 100), "resumed protection advances");
        equal(25, 150 + PauseClock.offset(525, false, accumulated, 100) - 525, "resumed spawn delay");
        equal(125, PauseClock.time(1000, true, accumulated, 525), "second pause");
        accumulated = PauseClock.offset(1000, true, accumulated, 525);
        equal(125, PauseClock.time(1000, false, accumulated, 525), "second resume");
        equal(150, PauseClock.time(1025, false, accumulated, 525), "spawn deadline reached");
        equal(125 + 2400, PauseClock.time(1000, true, 400, 525) + 2400,
                "new protection granted while paused");
        System.out.println("Pause clock contract passed");
    }

    private static void equal(long expected, long actual, String description) {
        if (expected != actual) throw new AssertionError(description + ": " + actual + " != " + expected);
    }
}
