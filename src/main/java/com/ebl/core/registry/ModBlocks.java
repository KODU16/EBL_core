package com.ebl.core.registry;

import com.ebl.core.EBLCore;
import com.ebl.core.block.TieredMechanicalBlock;
import com.ebl.core.block.TieredMechanicalBlock.VoltageTier;
import com.ebl.core.item.DataTerminalItem;
import com.ebl.core.item.SpawnerStatusViewerItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Registers the mechanical blocks and the small set of EBL inventory items. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EBLCore.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EBLCore.MOD_ID);

    public static final DeferredBlock<Block> TIER_1_MECHANICAL_BLOCK = registerBlock(
            "tier_1_mechanical_block", Blocks.COPPER_BLOCK, VoltageTier.ULV, VoltageTier.LV);
    public static final DeferredBlock<Block> TIER_2_MECHANICAL_BLOCK = registerBlock(
            "tier_2_mechanical_block", Blocks.IRON_BLOCK, VoltageTier.LV, VoltageTier.MV);
    public static final DeferredBlock<Block> TIER_3_MECHANICAL_BLOCK = registerBlock(
            "tier_3_mechanical_block", Blocks.GOLD_BLOCK, VoltageTier.MV, VoltageTier.HV);
    public static final DeferredBlock<Block> TIER_4_MECHANICAL_BLOCK = registerBlock(
            "tier_4_mechanical_block", Blocks.DIAMOND_BLOCK, VoltageTier.HV, VoltageTier.EV);
    public static final DeferredBlock<Block> TIER_5_MECHANICAL_BLOCK = registerBlock(
            "tier_5_mechanical_block", Blocks.NETHERITE_BLOCK, VoltageTier.EV, VoltageTier.IV);

    // Copies every stone property, including its hardness, while Sable mass is supplied by data.
    public static final DeferredBlock<Block> MASS_PLACEHOLDER_BLOCK = BLOCKS.register(
            "mass_placeholder_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));

    public static final DeferredItem<Item> DATA_TERMINAL = ITEMS.register(
            "data_terminal", () -> new DataTerminalItem(new Item.Properties().stacksTo(1)));

    // All stacks control the same persistent world state rather than independent item flags.
    public static final DeferredItem<Item> ENEMY_SPAWN_SWITCH = ITEMS.register(
            "enemy_spawn_switch", () -> new com.ebl.core.item.EnemySpawnSwitchItem(new Item.Properties().stacksTo(1)));

    // Reads the current encounter without changing any Spawner state.
    public static final DeferredItem<Item> SPAWNER_STATUS_VIEWER = ITEMS.register(
            "spawner_status_viewer", () -> new SpawnerStatusViewerItem(new Item.Properties().stacksTo(1)));

    public static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = List.of(
            registerBlockItem("tier_1_mechanical_block", TIER_1_MECHANICAL_BLOCK),
            registerBlockItem("tier_2_mechanical_block", TIER_2_MECHANICAL_BLOCK),
            registerBlockItem("tier_3_mechanical_block", TIER_3_MECHANICAL_BLOCK),
            registerBlockItem("tier_4_mechanical_block", TIER_4_MECHANICAL_BLOCK),
            registerBlockItem("tier_5_mechanical_block", TIER_5_MECHANICAL_BLOCK),
            registerBlockItem("mass_placeholder_block", MASS_PLACEHOLDER_BLOCK));

    // Shared, tiered currency for recovered machinery and factory output.
    public static final List<DeferredItem<Item>> MODULES = java.util.stream.Stream.of("lv","mv","hv","ev","iv","luv","zpm")
            .map(tier -> ITEMS.registerSimpleItem(tier + "_ship_module")).toList();

    // NPC kiosks cannot be harvested and placed as standalone shops.
    public static final DeferredBlock<com.ebl.core.fleet.TradeBlock> MARKET = BLOCKS.register(
        "hauler_market", () -> new com.ebl.core.fleet.TradeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .lightLevel(s -> 12).noLootTable()));

    private ModBlocks() {
    }

    private static DeferredBlock<Block> registerBlock(String name, Block textureSource,
                                                       VoltageTier lowerTier, VoltageTier upperTier) {
        return BLOCKS.register(name, () -> new TieredMechanicalBlock(
                BlockBehaviour.Properties.ofFullCopy(textureSource), lowerTier, upperTier));
    }

    private static DeferredItem<BlockItem> registerBlockItem(String name, DeferredBlock<Block> block) {
        return ITEMS.registerSimpleBlockItem(name, block);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
