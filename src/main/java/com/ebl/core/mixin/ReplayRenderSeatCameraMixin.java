package com.ebl.core.mixin;

import com.ebl.core.client.replay.ReplaySeatView;
import dev.ryanhcode.sable.mixinhelpers.camera.new_camera_types.SableCameraTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The actual render camera can still target the recorded player directly during spectating. */
@Mixin(Camera.class)
public abstract class ReplayRenderSeatCameraMixin {
    @Shadow private boolean detached;
    @Shadow private float eyeHeight;
    @Shadow private float eyeHeightOld;
    @Shadow private float yRot;
    @Shadow private float xRot;
    @Shadow(remap = false) private float roll;
    @Shadow @Final private Quaternionf rotation;
    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void move(float distance, float y, float x);
    @Shadow private float getMaxZoom(float distance) { throw new AssertionError(); }

    @Inject(method = "setup", at = @At("TAIL"))
    private void eblCore$levelReplaySeatCamera(BlockGetter level, Entity entity, boolean detached,
                                              boolean reverse, float partialTick, CallbackInfo ci) {
        if (!ReplaySeatView.followsPlayer(entity)) return;
        var ship = ReplaySeatView.ship(entity);
        if (ship == null) return;

        var type = Minecraft.getInstance().options.getCameraType();
        boolean shipOrbit = type == SableCameraTypes.SUB_LEVEL_VIEW || type == SableCameraTypes.SUB_LEVEL_VIEW_UNLOCKED;
        // A ship-orbit mode inherited from live play should follow the rider, not the ship center.
        this.detached = detached && !shipOrbit;
        this.yRot = ReplaySeatView.worldYaw(ship, entity.getViewYRot(partialTick));
        this.xRot = entity.getViewXRot(partialTick);
        if (this.detached && reverse) {
            this.yRot += 180.0F;
            this.xRot = -this.xRot;
        }
        this.roll = 0.0F;
        // Set the finished orientation directly so Sable's setRotation hook cannot tilt it again.
        rotation.rotationYXZ(Mth.PI - this.yRot * Mth.DEG_TO_RAD, -this.xRot * Mth.DEG_TO_RAD, 0.0F);
        forwards.set(0.0F, 0.0F, -1.0F).rotate(rotation);
        up.set(0.0F, 1.0F, 0.0F).rotate(rotation);
        left.set(-1.0F, 0.0F, 0.0F).rotate(rotation);

        Vec3 previous = ReplaySeatView.worldPosition(entity, new Vec3(entity.xo, entity.yo, entity.zo), eyeHeightOld);
        Vec3 current = ReplaySeatView.worldPosition(entity, entity.position(), eyeHeight);
        setPosition(previous.lerp(current, partialTick));
        if (this.detached) {
            float scale = entity instanceof LivingEntity living ? living.getScale() : 1.0F;
            float distance = ClientHooks.getDetachedCameraDistance((Camera) (Object) this, reverse, scale, 4.0F);
            move(-getMaxZoom(distance * scale), 0.0F, 0.0F);
        }
    }
}
