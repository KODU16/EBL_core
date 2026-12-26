package com.ebl.core.mixin;

import com.ebl.core.compat.CannonMagazine;
import com.ebl.core.compat.CannonMagazineAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import rbasamoyai.createbigcannons.cannon_control.contraption.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Persist the magazine with the assembled cannon, including saves and client synchronization. */
@org.spongepowered.asm.mixin.Pseudo
@Mixin(targets="com.cainiao1053.cbcmoreshells.cannon_control.contraption.MountedProjectileRackContraption",remap=false)
public abstract class CannonMagazineProjectileRackMixin implements CannonMagazineAccess {
    @Unique private CannonMagazine eblCore$magazine;
    @Override public CannonMagazine eblCore$magazine() {
        if(eblCore$magazine==null) eblCore$magazine=new CannonMagazine((AbstractMountedCannonContraption)(Object)this);
        return eblCore$magazine;
    }
    @Inject(method="writeNBT",at=@At("RETURN"))
    private void eblCore$save(HolderLookup.Provider lookup,boolean client,CallbackInfoReturnable<CompoundTag> cir) {
        cir.getReturnValue().put("ebl_core:magazine",eblCore$magazine().serializeNBT(lookup));
    }
    @Inject(method="readNBT",at=@At("RETURN"))
    private void eblCore$read(Level level,CompoundTag tag,boolean client,CallbackInfo ci) {
        if(tag.contains("ebl_core:magazine")) eblCore$magazine().deserializeNBT(level.registryAccess(),tag.getCompound("ebl_core:magazine"));
    }
    @Inject(method="tick",at=@At("RETURN"))
    private void eblCore$cases(Level level,PitchOrientedContraptionEntity entity,CallbackInfo ci) {
        eblCore$magazine().collect(entity);
    }
    @Inject(method="fireShot",at=@At("HEAD"),cancellable=true)
    private void eblCore$load(ServerLevel level,PitchOrientedContraptionEntity entity,CallbackInfo ci) {
        if(!eblCore$magazine().prepare(entity)) ci.cancel();
    }
}
