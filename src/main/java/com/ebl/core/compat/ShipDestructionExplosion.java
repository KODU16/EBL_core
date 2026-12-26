package com.ebl.core.compat;

import com.ebl.core.mixin.ExplosionAccessor;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;

/** Uses the HE shell effect at the current world-space ship bounds center. */
public final class ShipDestructionExplosion {
    private ShipDestructionExplosion() {}

    public static void detonate(ServerLevel level, BoundingBox3dc bounds) {
        var center = bounds.center();
        double radius = Math.max(bounds.width(), Math.max(bounds.height(), bounds.length())) * 0.5;
        if (!Double.isFinite(radius) || radius <= 0 || radius > Float.MAX_VALUE
                || !Double.isFinite(center.x) || !Double.isFinite(center.y) || !Double.isFinite(center.z)) return;
        var explosion = new BlockPreservingShellExplosion(level, center.x, center.y, center.z, (float) radius);
        CreateBigCannons.handleCustomExplosion(level, explosion);
    }

    /** Preserves terrain and ship blocks while retaining CBC particles, sound and entity damage. */
    private static final class BlockPreservingShellExplosion extends ShellExplosion {
        private BlockPreservingShellExplosion(ServerLevel level, double x, double y, double z, float radius) {
            // CBC doubles entity power for its reach, so halve it to match the requested radius.
            super(level, null, null, x, y, z, radius, radius * 0.5F, false, Explosion.BlockInteraction.KEEP);
            ((ExplosionAccessor) (Object) this).eblCore$setDamageCalculator(new ExplosionDamageCalculator() {
                @Override
                public boolean shouldBlockExplode(Explosion explosion, BlockGetter world, BlockPos pos,
                                                  BlockState state, float power) {
                    return false;
                }
            });
            super.setCanDamageTerrain(false);
        }

        // CBC recomputes this flag when handling an explosion; never allow terrain damage.
        @Override public void setCanDamageTerrain(boolean ignored) { super.setCanDamageTerrain(false); }

        // Also disable HE-shell block transformations such as scorching surrounding blocks.
        @Override
        public void editBlock(Level level, BlockPos pos, BlockState state, FluidState fluid, float power) {}
    }
}
