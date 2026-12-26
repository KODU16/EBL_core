package com.ebl.core.spawn;

/** Display-only cache, updated from the server and reset when disconnecting. */
public final class SpawnPauseClientState {
    private static boolean paused;
    private SpawnPauseClientState() {}
    public static boolean isPaused() { return paused; }
    public static void setPaused(boolean value) { paused = value; }
}
