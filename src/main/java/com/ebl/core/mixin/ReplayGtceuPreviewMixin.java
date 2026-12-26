package com.ebl.core.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps ModularUI's preview level from initializing against incomplete replay registries. */
@Pseudo
@Mixin(targets = "com.gregtechceu.gtceu.integration.recipeviewer.jei.MultiblockInfoJeiCategory", remap = false)
public abstract class ReplayGtceuPreviewMixin {
    @Inject(method = "registerRecipes(Lmezz/jei/api/registration/IRecipeRegistration;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void eblCore$skipUnavailableReplayPreviews(CallbackInfo ci) {
        if (eblCore$isReplayOpen() && !eblCore$hasPreviewDimensionRegistry()) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean eblCore$isReplayOpen() {
        try {
            Class<?> replay = Class.forName("com.replaymod.replay.ReplayModReplay");
            Object instance = replay.getField("instance").get(null);
            return instance != null && replay.getMethod("getReplayHandler").invoke(instance) != null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    @Unique
    private static boolean eblCore$hasPreviewDimensionRegistry() {
        try {
            // Inspect the same registry source SchemaLevel uses without initializing that class.
            Class<?> container = Class.forName("brachy.modularui.utils.RegistryAccessContainer");
            Object current = container.getMethod("current").invoke(null);
            return current instanceof RegistryAccess access && access.registry(Registries.DIMENSION_TYPE).isPresent();
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
