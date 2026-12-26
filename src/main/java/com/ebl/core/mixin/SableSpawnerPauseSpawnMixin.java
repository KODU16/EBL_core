package com.ebl.core.mixin;

import com.ebl.core.spawn.SpawnPauseControl;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blocks enemy placement only; controller combat, FTL and debris updates keep running. */
@Pseudo
@Mixin(targets = "dev.sablespawner.spawn.Spawner", remap = false)
public abstract class SableSpawnerPauseSpawnMixin {
    // Prevent announcements as well as hull placement while the refresh switch is paused.
    @Inject(method = "prepareEnemyArrival", at = @At("HEAD"), cancellable = true, require = 0)
    private void eblCore$pauseEnemyArrival(dev.sablespawner.spawn.session.spawnqueue.SpawnTicket ticket,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (SpawnPauseControl.isPaused()) cir.setReturnValue(false);
    }

    @Inject(method = "spawnEnemyOfTicket", at = @At("HEAD"), cancellable = true)
    private void eblCore$pauseEnemyPlacement(dev.sablespawner.spawn.session.spawnqueue.SpawnTicket ticket,
                                             CallbackInfoReturnable<ObjectList<ServerSubLevel>> cir) {
        if (SpawnPauseControl.isPaused()) cir.setReturnValue(new ObjectArrayList<>());
    }
}
