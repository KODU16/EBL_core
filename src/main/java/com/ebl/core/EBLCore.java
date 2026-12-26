package com.ebl.core;

import com.ebl.core.registry.ModBlocks;
import com.ebl.core.registry.ModCreativeTabs;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Registers the shared EBL content.
 */
@Mod(EBLCore.MOD_ID)
public final class EBLCore {
    public static final String MOD_ID = "ebl_core";

    public EBLCore(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        modEventBus.addListener(com.ebl.core.fleet.FleetOrder::register);
        ModCreativeTabs.register(modEventBus);
        // Synchronize persistent pause state to joining players and every client after a toggle.
        modEventBus.addListener(com.ebl.core.spawn.SpawnPausePayload::register);
        // Terminal progress is requested only while its screen is open.
        modEventBus.addListener(com.ebl.core.spawn.SpawnerProgressPayload::register);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.ebl.core.spawn.SpawnPauseControl::onPlayerJoin);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.ebl.core.spawn.SpawnPauseControl::onDimensionChange);
    }
}
