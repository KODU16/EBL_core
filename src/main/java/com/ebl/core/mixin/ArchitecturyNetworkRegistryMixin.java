package com.ebl.core.mixin;

import java.util.Collections;
import java.util.Map;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Protects Architectury packet registration from parallel NeoForge mod initialization. */
@Pseudo
@Mixin(targets = "dev.architectury.impl.NetworkAggregator", remap = false)
public abstract class ArchitecturyNetworkRegistryMixin {
    @Shadow @Final @Mutable public static Map<?, ?> C2S_TYPE;
    @Shadow @Final @Mutable public static Map<?, ?> S2C_TYPE;
    @Shadow @Final @Mutable public static Map<?, ?> C2S_RECEIVER;
    @Shadow @Final @Mutable public static Map<?, ?> S2C_RECEIVER;
    @Shadow @Final @Mutable public static Map<?, ?> C2S_CODECS;
    @Shadow @Final @Mutable public static Map<?, ?> S2C_CODECS;
    @Shadow @Final @Mutable public static Map<?, ?> C2S_TRANSFORMERS;
    @Shadow @Final @Mutable public static Map<?, ?> S2C_TRANSFORMERS;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void eblCore$protectPacketRegistries(CallbackInfo ci) {
        // Class initialization finishes before any mod can register its packets.
        C2S_TYPE = Collections.synchronizedMap(C2S_TYPE);
        S2C_TYPE = Collections.synchronizedMap(S2C_TYPE);
        C2S_RECEIVER = Collections.synchronizedMap(C2S_RECEIVER);
        S2C_RECEIVER = Collections.synchronizedMap(S2C_RECEIVER);
        C2S_CODECS = Collections.synchronizedMap(C2S_CODECS);
        S2C_CODECS = Collections.synchronizedMap(S2C_CODECS);
        // Empty transformer chains may be null, so ConcurrentHashMap is unsuitable.
        C2S_TRANSFORMERS = Collections.synchronizedMap(C2S_TRANSFORMERS);
        S2C_TRANSFORMERS = Collections.synchronizedMap(S2C_TRANSFORMERS);
    }
}
