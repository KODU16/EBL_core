package com.ebl.core.spawn;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** One shared persistent state and clock for this save, across all dimensions and players. */
public final class SpawnPauseData extends SavedData {
    private static final Factory<SpawnPauseData> FACTORY = new Factory<>(SpawnPauseData::new, SpawnPauseData::load, null);
    private boolean paused;
    private long pausedAt;
    private long accumulated;

    public static SpawnPauseData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "ebl_core_spawn_pause");
    }

    private static SpawnPauseData load(CompoundTag tag, HolderLookup.Provider registries) {
        var state = new SpawnPauseData();
        state.paused = tag.getBoolean("Paused");
        state.pausedAt = Math.max(0L, tag.getLong("PausedAt"));
        state.accumulated = Math.max(0L, tag.getLong("Accumulated"));
        return state;
    }

    public boolean isPaused() { return paused; }

    public boolean toggle(long now) {
        if (paused) {
            accumulated = PauseClock.offset(now, true, accumulated, pausedAt);
            paused = false;
        } else {
            pausedAt = now;
            paused = true;
        }
        setDirty();
        return paused;
    }

    public long clock(long now) {
        return PauseClock.time(now, paused, accumulated, pausedAt);
    }

    /** Spawn deadlines are stored on the frozen clock; the controller compares real server ticks. */
    public long toServerTime(long deadline, long now) {
        return deadline + PauseClock.offset(now, paused, accumulated, pausedAt);
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("Paused", paused);
        tag.putLong("PausedAt", pausedAt);
        tag.putLong("Accumulated", accumulated);
        return tag;
    }
}
