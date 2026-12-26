package com.ebl.core.mixin;

import com.ebl.core.client.replay.ReplaySeatView;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the replay spectator entity in the world frame when it copies a recorded rider. */
@Pseudo
@Mixin(targets = "com.replaymod.replay.camera.CameraEntity", remap = false)
public abstract class ReplayCameraEntitySeatMixin {
    @Shadow public abstract void setCameraPosition(double x, double y, double z);
    @Shadow public abstract void setCameraRotation(float yaw, float pitch, float roll);

    @Inject(method = "setCameraPosRot(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
    private void eblCore$copySeatInWorldSpace(Entity target, CallbackInfo ci) {
        if (!ReplaySeatView.followsPlayer(target)) return;
        var ship = ReplaySeatView.ship(target);
        if (ship == null) return;
        Vec3 current = ReplaySeatView.worldPosition(target, target.position(), 0.0);
        Vec3 previous = ReplaySeatView.worldPosition(target, new Vec3(target.xo, target.yo, target.zo), 0.0);
        Vec3 old = ReplaySeatView.worldPosition(target, new Vec3(target.xOld, target.yOld, target.zOld), 0.0);
        setCameraPosition(current.x, current.y, current.z);
        setCameraRotation(ReplaySeatView.worldYaw(ship, target.getYRot()), target.getXRot(), 0.0F);
        // Preserve smooth replay interpolation and the corrected starting point when leaving follow mode.
        Entity camera = (Entity) (Object) this;
        camera.xo = previous.x;
        camera.yo = previous.y;
        camera.zo = previous.z;
        camera.xOld = old.x;
        camera.yOld = old.y;
        camera.zOld = old.z;
        camera.yRotO = ReplaySeatView.worldYaw(ship, target.yRotO);
        camera.xRotO = target.xRotO;
    }
}
