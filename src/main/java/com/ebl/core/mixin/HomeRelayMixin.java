package com.ebl.core.mixin;

import com.ebl.core.fleet.RelayState;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reject outbound home jumps before DeepSpace queues a pending galaxy generation request. */
@Pseudo
@Mixin(targets="world.landfall.deepspace.server.HyperRelayJumpManager",remap=false)
public abstract class HomeRelayMixin {
    @Inject(method="tryStartJump(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerLevel;Ldev/ryanhcode/sable/sublevel/SubLevel;)Z",at=@At("HEAD"),cancellable=true)
    private static void ebl$gate(MinecraftServer server,ServerLevel level,SubLevel ship,CallbackInfoReturnable<Boolean> cir){
        if("deepspace:space".equals(level.dimension().location().toString()) && !RelayState.get(server).open())
            cir.setReturnValue(false);
    }
}
