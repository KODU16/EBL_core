package com.ebl.core.spawn;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Server authority for toggles and read-only clock access from optional Spawner hooks. */
public final class SpawnPauseControl {
    private SpawnPauseControl() {}

    public static boolean isPaused() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && SpawnPauseData.get(server).isPaused();
    }

    public static long clock() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return 0L;
        return SpawnPauseData.get(server).clock(server.overworld().getGameTime());
    }

    public static long toServerTime(long deadline) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return deadline;
        return SpawnPauseData.get(server).toServerTime(deadline, server.overworld().getGameTime());
    }

    public static boolean toggle(MinecraftServer server) {
        boolean paused = SpawnPauseData.get(server).toggle(server.overworld().getGameTime());
        // Broadcast the authoritative state so every copy of the item changes appearance together.
        PacketDistributor.sendToAllPlayers(new SpawnPausePayload(paused));
        return paused;
    }

    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getEntity());
    }

    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getEntity());
    }

    private static void sync(net.minecraft.world.entity.player.Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer,
                    new SpawnPausePayload(SpawnPauseData.get(serverPlayer.server).isPaused()));
        }
    }
}
