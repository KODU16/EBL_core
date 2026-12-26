package com.ebl.core.mixin;

import com.ebl.core.compat.ShipDestructionExplosion;
import dev.sablespawner.spawn.session.tracker.entry.EnemySubLevelEntry;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hooks the actual destruction transition for every Spawner enemy blueprint. */
@Pseudo
@Mixin(targets = "dev.sablespawner.spawn.EnemyControl", remap = false)
public abstract class SableSpawnerEnemyControlMixin {
    @Shadow ServerLevel LEVEL;

    // Weak entries prevent repeated explosions without retaining old enemy records.
    @Unique
    private final Set<EnemySubLevelEntry> eblCore$exploded =
            Collections.newSetFromMap(new WeakHashMap<>());

    @Inject(method = "onEnemyShipDestroyed(Ldev/sablespawner/spawn/session/tracker/entry/EnemySubLevelEntry;)V",
            at = @At("HEAD"))
    private void eblCore$onEnemyDestroyed(EnemySubLevelEntry enemy, CallbackInfo ci) {
        if (enemy == null || !enemy.isDestroyed() || enemy.getSublevel().isRemoved()) return;
        if (eblCore$exploded.add(enemy)) {
            ShipDestructionExplosion.detonate(LEVEL, enemy.getSublevel().boundingBox());
        }
    }
}
