package com.ebl.core.spawn;

/** Rejects delayed replies from a terminal that has already been closed or replaced. */
public final class SpawnerProgressClientState {
    private static int session;
    private static SpawnerProgressPayload current;

    private SpawnerProgressClientState() {}

    public static int beginSession() {
        current = null;
        return ++session;
    }

    public static void accept(SpawnerProgressPayload payload) {
        if (payload.session() == session) current = payload;
    }

    public static SpawnerProgressPayload current() { return current; }
}
