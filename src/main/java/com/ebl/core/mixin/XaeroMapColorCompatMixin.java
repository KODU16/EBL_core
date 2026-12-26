package com.ebl.core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.logging.LogUtils;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps background map rendering from synchronously requesting server chunks. */
@Pseudo
@Mixin(targets = "xaero.map.MapWriter", remap = false)
public abstract class XaeroMapColorCompatMixin {
    @Unique
    private static final AtomicBoolean eblCore$reportedCachedColor = new AtomicBoolean();

    @WrapOperation(method = "hasVanillaColor", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getMapColor(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/MapColor;"))
    private MapColor eblCore$backgroundMapColor(BlockState state, BlockGetter view,
                                               BlockPos pos, Operation<MapColor> original) {
        // Bountiful Fares reads live blocks here, even for unrelated block states.
        if (view instanceof ServerLevel level && !level.getServer().isSameThread()) {
            if (eblCore$reportedCachedColor.compareAndSet(false, true)) {
                LogUtils.getLogger().info("[EBL MapColor] Background server map color uses cached state color; thread={}",
                        Thread.currentThread().getName());
            }
            return ((BlockStateMapColorAccessor) (Object) state).eblCore$cachedMapColor();
        }
        return original.call(state, view, pos);
    }
}
