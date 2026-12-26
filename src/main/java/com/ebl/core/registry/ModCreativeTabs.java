package com.ebl.core.registry;

import com.ebl.core.EBLCore;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Owns the single creative tab containing every registered EBL item. */
public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EBLCore.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EBL_CORE = TABS.register(
            "ebl_core",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ebl_core"))
                    .icon(() -> ModBlocks.DATA_TERMINAL.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        ModBlocks.BLOCK_ITEMS.forEach(output::accept);
                        ModBlocks.MODULES.forEach(output::accept);
                        output.accept(ModBlocks.DATA_TERMINAL.get());
                        output.accept(ModBlocks.ENEMY_SPAWN_SWITCH.get());
                        output.accept(ModBlocks.SPAWNER_STATUS_VIEWER.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
