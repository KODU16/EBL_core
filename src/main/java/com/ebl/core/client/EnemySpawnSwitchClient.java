package com.ebl.core.client;

import com.ebl.core.EBLCore;
import com.ebl.core.registry.ModBlocks;
import com.ebl.core.spawn.SpawnPauseClientState;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Applies a model override to every visible switch, including stacks in inventories. */
@EventBusSubscriber(modid = EBLCore.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EnemySpawnSwitchClient {
    private EnemySpawnSwitchClient() {}

    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModBlocks.ENEMY_SPAWN_SWITCH.get(),
                ResourceLocation.fromNamespaceAndPath(EBLCore.MOD_ID, "spawn_paused"),
                (stack, level, entity, seed) -> SpawnPauseClientState.isPaused() ? 1.0F : 0.0F));
    }

    /** Never let the previous save's red icon leak into another server or the main menu. */
    @EventBusSubscriber(modid = EBLCore.MOD_ID, value = Dist.CLIENT)
    public static final class ConnectionEvents {
        private ConnectionEvents() {}
        @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            SpawnPauseClientState.setPaused(false);
        }
    }
}
