package com.ebl.core.mixin;
import com.ebl.core.compat.CannonMagazineAccess;
import net.minecraft.world.entity.Entity;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Destruction and disassembly return inventory; chunk unload and dimension transfer preserve it. */
@Mixin(Entity.class)
public abstract class CannonMagazineDropMixin {
    @Inject(method="remove",at=@At("HEAD"))
    private void eblCore$drop(Entity.RemovalReason reason,CallbackInfo ci) {
        if(reason.shouldDestroy() && (Object)this instanceof PitchOrientedContraptionEntity entity
                && entity.getContraption() instanceof CannonMagazineAccess access)
            access.eblCore$magazine().drop(entity);
    }
}
