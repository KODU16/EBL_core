package com.ebl.core.mixin;

import com.ebl.core.spawn.SpawnPauseControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** All protection reads and writes use one persistent clock excluding paused game ticks. */
@Pseudo
@Mixin(targets = "dev.sablespawner.player.PlayerStatus", remap = false)
public abstract class SableSpawnerPauseProtectionMixin {
    @Redirect(method = {"protect()V", "protect(J)V", "removeProtect()V", "isInProtection()Z", "getProtectionExpireTime()J"},
            at = @At(value = "INVOKE", target = "Ldev/sablespawner/util/AccessUtil;getGameTime()J"))
    private long eblCore$protectionClock() {
        return SpawnPauseControl.clock();
    }
}
