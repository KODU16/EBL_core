package com.ebl.core.mixin;
import com.ebl.core.compat.CannonMagazineAccess;
import net.neoforged.neoforge.items.IItemHandler;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Mounts already forward this entity capability; leave autocannon storage intact. */
@Mixin(value=PitchOrientedContraptionEntity.class,remap=false)
public abstract class CannonMagazineEntityMixin {
    @Inject(method="getItemHandler",at=@At("HEAD"),cancellable=true)
    private void eblCore$inventory(CallbackInfoReturnable<IItemHandler> cir) {
        var entity=(PitchOrientedContraptionEntity)(Object)this;
        if(entity.getContraption() instanceof CannonMagazineAccess access) cir.setReturnValue(access.eblCore$magazine());
    }
}
