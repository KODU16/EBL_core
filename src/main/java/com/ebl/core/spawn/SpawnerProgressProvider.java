package com.ebl.core.spawn;

import dev.sablespawner.manager.datapack.property.config.WorldConfig;
import dev.sablespawner.player.WorldScoreData;
import dev.sablespawner.util.AccessUtil;
import net.minecraft.server.level.ServerPlayer;

/** Reads the same save-wide score and dimension thresholds used by enemy selection. */
public final class SpawnerProgressProvider {
    private SpawnerProgressProvider() {}

    public static SpawnerProgressPayload snapshot(ServerPlayer player, int session) {
        String dimension = player.serverLevel().dimension().location().toString();
        var manager = AccessUtil.getDatapackManager();
        if (!AccessUtil.isServerReady() || manager == null || manager.getDEFAULT_CONFIG() == null) {
            return SpawnerProgressPayload.unavailable(session, dimension);
        }
        WorldConfig config = manager.worldConfigQuery().ofDimension(player.serverLevel()).collect();
        if (config == null) {
            config = WorldConfig.of(manager.getDEFAULT_CONFIG(), null, WorldConfig.Pattern.invalid);
        }
        long score = WorldScoreData.get(player.server).getScore();
        var thresholds = config.getWorldLevel();
        int level = config.getScoreLevel(score);
        int max = Math.max(1, thresholds.size());
        long floor = thresholds.isEmpty() ? 0 : Math.max(0, thresholds.get(level - 1));
        long next = level < max ? thresholds.get(level) : -1;
        return new SpawnerProgressPayload(session, true, dimension, score, level, max, floor, next);
    }
}
