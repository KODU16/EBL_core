package com.ebl.core.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Avoids loading optional ship and cannon classes when their mods are absent. */
public final class EBLCompatibilityPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        var mods = FMLLoader.getLoadingModList();
        // Keep the relay hook optional for installations without DeepSpace.
        if (mixinClassName.endsWith("HomeRelayMixin")) return mods != null && mods.getModFileById("deepspace") != null && mods.getModFileById("sable") != null;
        // Cannon hooks only resolve when CBC is available.
        if (mixinClassName.contains("CannonMagazine")) return mods != null && mods.getModFileById("createbigcannons") != null;
        // The preview workaround targets only the ReforgedPlay and GTCEu JEI combination.
        if (mixinClassName.endsWith("ReplayGtceuPreviewMixin")) {
            return mods != null && mods.getModFileById("reforgedplaymod") != null
                    && mods.getModFileById("gtceu") != null && mods.getModFileById("jei") != null;
        }
        // Replay camera hooks only load when the Sable and ReforgedPlay APIs are both present.
        if (mixinClassName.endsWith("ReplayCameraEntitySeatMixin") || mixinClassName.endsWith("ReplayRenderSeatCameraMixin")) {
            return mods != null && mods.getModFileById("reforgedplaymod") != null
                    && mods.getModFileById("sable") != null;
        }
        // This workaround is scoped to the installed background-map/color callback pair.
        if (mixinClassName.endsWith("XaeroMapColorCompatMixin")
                || mixinClassName.endsWith("BlockStateMapColorAccessor")) {
            return mods != null && mods.getModFileById("xaeroworldmap") != null
                    && mods.getModFileById("bountifulfares") != null;
        }
        // Only activate the packet-registration compatibility fix with FTB Essentials.
        if (mixinClassName.endsWith("ArchitecturyNetworkRegistryMixin")) {
            return mods != null && mods.getModFileById("architectury") != null
                    && mods.getModFileById("ftbessentials") != null;
        }
        // Pause hooks operate independently of planet placement and cannon effects.
        if (mixinClassName.contains("SableSpawnerPause")) {
            return mods != null && mods.getModFileById("sablespawner") != null;
        }
        // Planet restrictions do not depend on the cannon explosion integration.
        if (mixinClassName.endsWith("SableSpawnerPlanetSpawnMixin")) {
            return mods != null && mods.getModFileById("sablespawner") != null
                    && mods.getModFileById("sable") != null
                    && mods.getModFileById("sable_schematic_api") != null
                    && mods.getModFileById("deepspace") != null;
        }
        if (!mixinClassName.endsWith("SableSpawnerEnemyControlMixin")) return true;
        return mods != null && mods.getModFileById("sablespawner") != null
                && mods.getModFileById("sable") != null
                && mods.getModFileById("createbigcannons") != null;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
