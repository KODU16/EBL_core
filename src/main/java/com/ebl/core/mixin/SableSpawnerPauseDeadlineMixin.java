package com.ebl.core.mixin;

import com.ebl.core.spawn.SpawnPauseControl;
import dev.sablespawner.player.PlayerStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Converts the frozen protection deadline for Spawner's real-time comparison at placement. */
@Pseudo
@Mixin(targets = "dev.sablespawner.spawn.session.spawnqueue.SpawnTicket", remap = false)
public abstract class SableSpawnerPauseDeadlineMixin {
    @Inject(method = "getScheduledSpawnTime", at = @At("RETURN"), cancellable = true)
    private void eblCore$preserveSpawnDelay(PlayerStatus status, CallbackInfoReturnable<Long> cir) {
        cir.setReturnValue(SpawnPauseControl.toServerTime(cir.getReturnValue()));
    }
}
