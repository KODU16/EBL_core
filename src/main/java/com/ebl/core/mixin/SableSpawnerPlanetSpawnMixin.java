package com.ebl.core.mixin;

import com.ebl.core.compat.PlanetSpawnPlacement;
import dev.rew1nd.sableschematicapi.survival.BlueprintPlacementPlan;
import dev.sablespawner.spawn.session.spawnqueue.SpawnTicket;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.server.level.ServerLevel;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies DeepSpace restrictions without modifying Sable Spawner's code or data. */
@Pseudo
@Mixin(targets = "dev.sablespawner.spawn.Spawner", remap = false)
public abstract class SableSpawnerPlanetSpawnMixin {
    @Shadow @Final private ServerLevel LEVEL;
    @Shadow public abstract boolean BoundBoxVacantDetection(ServerLevel level, BlueprintPlacementPlan plan);

    // Spawner 1.0.22 plans at the telegraph phase; older versions plan directly during placement.
    @Redirect(method = {"spawnEnemyOfTicket", "prepareEnemyArrival"}, require = 1, at = @At(value = "INVOKE",
            target = "Ldev/sablespawner/util/SpawnPatternUtil;newSableBlueprintPlacementPlan(Ldev/sablespawner/spawn/session/spawnqueue/SpawnTicket;Lorg/joml/Vector3d;)Lit/unimi/dsi/fastutil/objects/ObjectList;"))
    private ObjectList<BlueprintPlacementPlan> eblCore$chooseAwayFromPlanets(SpawnTicket ticket, Vector3d target) {
        return PlanetSpawnPlacement.select(LEVEL, ticket, target, plan -> BoundBoxVacantDetection(LEVEL, plan));
    }

    // Final validation also protects direct/manual Spawner placement calls.
    @Inject(method = "BoundBoxVacantDetection", at = @At("HEAD"), cancellable = true)
    private void eblCore$rejectPlanetCollision(ServerLevel level, BlueprintPlacementPlan plan,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (!PlanetSpawnPlacement.isAllowed(level, plan)) cir.setReturnValue(false);
    }
}
