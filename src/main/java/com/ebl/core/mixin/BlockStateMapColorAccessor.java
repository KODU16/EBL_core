package com.ebl.core.mixin;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the immutable color without invoking world-dependent mod callbacks. */
@Mixin(value = BlockBehaviour.BlockStateBase.class, remap = false)
public interface BlockStateMapColorAccessor {
    @Accessor("mapColor")
    MapColor eblCore$cachedMapColor();
}
