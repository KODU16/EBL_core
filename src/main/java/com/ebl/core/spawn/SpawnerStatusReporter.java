package com.ebl.core.spawn;

import dev.sablespawner.manager.datapack.property.sublevel.EnemyProperty;
import dev.sablespawner.player.PlayerStatus;
import dev.sablespawner.spawn.EnemyControl;
import dev.sablespawner.spawn.session.spawnqueue.SpawnTicket;
import dev.sablespawner.spawn.session.tracker.entry.DebrisSubLevelEntry;
import dev.sablespawner.spawn.session.tracker.entry.EnemySubLevelEntry;
import dev.sablespawner.util.AccessUtil;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

/** Builds server-authoritative chat output for the status viewer item. */
public final class SpawnerStatusReporter {
    private SpawnerStatusReporter() {
    }

    public static void report(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("message.ebl_core.spawner_status.header")
                .withStyle(ChatFormatting.GOLD));

        if (!ModList.get().isLoaded("sablespawner") || AccessUtil.getGlobalControl() == null
                || AccessUtil.getPlayerManager() == null) {
            player.sendSystemMessage(Component.translatable("message.ebl_core.spawner_status.unavailable")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        if (SpawnPauseControl.isPaused()) {
            player.sendSystemMessage(Component.translatable("message.ebl_core.spawner_status.paused")
                    .withStyle(ChatFormatting.RED));
        }

        String dimension = player.serverLevel().dimension().location().toString();
        EnemyControl controller = AccessUtil.getGlobalControl().CONTROLLERS.get(dimension);
        PlayerStatus playerStatus = AccessUtil.getPlayerManager().getStatus(player);
        if (controller == null || playerStatus == null) {
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.unmanaged_dimension", dimension)
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        var enemies = controller.getENEMY_TRACKER().query().ofTarget(player.getUUID()).collect();
        var debris = controller.getDEBRIS_TRACKER().query().ofTarget(player.getUUID()).collect();
        boolean protectedNow = playerStatus.isInProtection();

        if (!enemies.isEmpty()) {
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.stage_enemy", enemies.size())
                    .withStyle(ChatFormatting.RED));
            for (EnemySubLevelEntry enemy : enemies) {
                sendEnemy(player, enemy);
            }
        } else if (!debris.isEmpty()) {
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.stage_debris", debris.size())
                    .withStyle(ChatFormatting.YELLOW));
            for (DebrisSubLevelEntry entry : debris) {
                sendDebris(player, entry);
            }
        } else if (protectedNow) {
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.stage_protection",
                    formatTicks(playerStatus.getProtectionExpireTime()))
                    .withStyle(ChatFormatting.GREEN));
        } else {
            sendQueueState(player, controller, playerStatus);
        }

        // Protection can overlap a wreck, so report it as a secondary timer too.
        if (protectedNow && (!enemies.isEmpty() || !debris.isEmpty())) {
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.protection_remaining",
                    formatTicks(playerStatus.getProtectionExpireTime()))
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    private static void sendEnemy(ServerPlayer player, EnemySubLevelEntry enemy) {
        EnemyProperty property = enemy.getProperty();
        String displayName = enemy.getSublevel().getName() == null
                ? enemy.getUuid().toString()
                : enemy.getSublevel().getName();
        long remainingLife = property.getLifeTime() == -1
                ? -1
                : Math.max(0, property.getLifeTime() - enemy.getExistTime());
        String mass = String.format(Locale.ROOT, "%.1f%%", enemy.getMassPercentage());

        player.sendSystemMessage(Component.translatable(
                "message.ebl_core.spawner_status.enemy_detail",
                displayName,
                property.getPackName(),
                property.getSchematicName(),
                mass,
                formatTicks(remainingLife),
                property.getDespawnDistance()
        ).withStyle(ChatFormatting.GRAY));

        if (enemy.isFTLCharging()) {
            long chargeRemaining = enemy.getFTLChargeStartTime() < 0
                    ? property.getFTLChargeDuration()
                    : Math.max(0, enemy.getFTLChargeStartTime()
                            + property.getFTLChargeDuration() - AccessUtil.getGameTime());
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.ftl_charging", formatTicks(chargeRemaining))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    private static void sendDebris(ServerPlayer player, DebrisSubLevelEntry debris) {
        String sourceName = debris.getSourceName() == null
                ? debris.getUuid().toString()
                : debris.getSourceName();
        Component cause = Component.translatable(
                "message.ebl_core.spawner_status.debris_cause." + debris.getCause().name());
        player.sendSystemMessage(Component.translatable(
                "message.ebl_core.spawner_status.debris_detail",
                sourceName, cause, formatTicks(debris.getRemainingTime()))
                .withStyle(ChatFormatting.GRAY));
    }

    private static void sendQueueState(ServerPlayer player, EnemyControl controller, PlayerStatus status) {
        SpawnTicket ticket = controller.getSPAWN_QUEUE().getQueue().get(player.getUUID());
        if (ticket == null) {
            player.sendSystemMessage(Component.translatable("message.ebl_core.spawner_status.no_ticket")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        long remaining = Math.max(0, ticket.getScheduledSpawnTime(status) - AccessUtil.getGameTime());
        if (remaining > 0) {
            player.sendSystemMessage(Component.translatable(
                    "message.ebl_core.spawner_status.stage_cooldown",
                    formatTicks(remaining),
                    ticket.property().getPackName(),
                    ticket.property().getSchematicName(),
                    ticket.amount(),
                    String.format(Locale.ROOT, "%.1f", ticket.distanceFromTarget()))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            player.sendSystemMessage(Component.translatable("message.ebl_core.spawner_status.ready")
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    private static Component formatTicks(long ticks) {
        if (ticks < 0) {
            return Component.translatable("message.ebl_core.spawner_status.infinite");
        }
        long totalSeconds = (ticks + 19) / 20;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return Component.literal(String.format(Locale.ROOT, "%d:%02d", minutes, seconds));
    }
}
