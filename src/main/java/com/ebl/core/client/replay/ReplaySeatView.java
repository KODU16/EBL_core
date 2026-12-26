package com.ebl.core.client.replay;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

/** Converts the recorded passenger's Sable plot pose into an upright replay view. */
public final class ReplaySeatView {
    private static final String REPLAY_CAMERA = "com.replaymod.replay.camera.CameraEntity";
    private static final String CONTROL_SEAT = "com.kodu16.vsie.content.controlseat.entity.ControlSeatMountEntity";

    private ReplaySeatView() { }

    public static boolean followsPlayer(Entity entity) {
        var camera = Minecraft.getInstance().player;
        return camera != null && camera != entity && entity instanceof Player
                && REPLAY_CAMERA.equals(camera.getClass().getName());
    }

    public static ClientSubLevel ship(Entity entity) {
        // Older recordings may have the passenger's plot coordinates without a restored mount link.
        if (Sable.HELPER.getContaining(entity.level(), entity.position()) instanceof ClientSubLevel ship) return ship;
        Entity vehicle = entity.getVehicle();
        if (vehicle != null && CONTROL_SEAT.equals(vehicle.getClass().getName())
                && Sable.HELPER.getContaining(entity.level(), vehicle.position()) instanceof ClientSubLevel ship) return ship;
        return null;
    }

    public static Vec3 worldPosition(Entity entity, Vec3 recordedPosition, double eyeHeight) {
        // Resolve each interpolation endpoint separately so mounting never lerps across the distant plot.
        Vec3 eye = recordedPosition.add(0.0, eyeHeight, 0.0);
        return Sable.HELPER.getContaining(entity.level(), recordedPosition) instanceof ClientSubLevel ship
                ? ship.renderPose().transformPosition(eye) : eye;
    }

    public static float worldYaw(ClientSubLevel ship, float recordedYaw) {
        var orientation = ship.renderPose().orientation();
        Vector3d forward = orientation.transform(new Vector3d(0.0, 0.0, 1.0));
        // The right axis still defines heading if the bow points almost vertically.
        double heading;
        if (forward.x * forward.x + forward.z * forward.z < 1.0E-8) {
            Vector3d right = orientation.transform(new Vector3d(1.0, 0.0, 0.0));
            heading = Math.atan2(right.z, right.x);
        } else {
            heading = Math.atan2(-forward.x, forward.z);
        }
        return Mth.wrapDegrees(recordedYaw + (float) Math.toDegrees(heading));
    }
}
