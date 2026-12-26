package com.ebl.core.spawn;

/** Converts real server ticks into a clock that excludes paused intervals. */
public final class PauseClock {
    private PauseClock() {}

    public static long offset(long now, boolean paused, long accumulated, long pausedAt) {
        return accumulated + (paused ? Math.max(0L, now - pausedAt) : 0L);
    }

    public static long time(long now, boolean paused, long accumulated, long pausedAt) {
        return now - offset(now, paused, accumulated, pausedAt);
    }
}
