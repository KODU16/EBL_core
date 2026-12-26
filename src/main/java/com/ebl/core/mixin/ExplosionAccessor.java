package com.ebl.core.mixin;

import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Allows the CBC shell effect to use a calculator that preserves all blocks. */
@Mixin(Explosion.class)
public interface ExplosionAccessor {
    @Mutable
    @Accessor("damageCalculator")
    void eblCore$setDamageCalculator(ExplosionDamageCalculator calculator);
}
