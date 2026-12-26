package com.ebl.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** A block that awards ten random GregTech parts when harvested by a player. */
public final class TieredMechanicalBlock extends Block {
    private static final int DROP_COUNT = 10;
    private static final String GREGTECH_NAMESPACE = "gtceu";
    private static final String[] COMPONENT_SUFFIXES = {
            "electric_motor", "electric_pump", "conveyor_module", "electric_piston",
            "robot_arm", "field_generator", "emitter", "sensor"
    };

    private final VoltageTier lowerTier;
    private final VoltageTier upperTier;

    public TieredMechanicalBlock(BlockBehaviour.Properties properties, VoltageTier lowerTier, VoltageTier upperTier) {
        super(properties.noLootTable());
        this.lowerTier = lowerTier;
        this.upperTier = upperTier;
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              BlockEntity blockEntity, ItemStack tool) {
        // The empty loot table lets the superclass retain mining stats without dropping this block.
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (level.isClientSide) {
            return;
        }

        List<Item> candidates = collectCandidates();
        if (candidates.isEmpty()) {
            return;
        }

        for (int i = 0; i < DROP_COUNT; i++) {
            Item reward = candidates.get(level.getRandom().nextInt(candidates.size()));
            popResource(level, pos, reward.getDefaultInstance());
        }
    }

    private List<Item> collectCandidates() {
        Set<Item> candidates = new LinkedHashSet<>();
        addTierCandidates(candidates, lowerTier);
        if (upperTier != lowerTier) {
            addTierCandidates(candidates, upperTier);
        }
        return new ArrayList<>(candidates);
    }

    private static void addTierCandidates(Set<Item> candidates, VoltageTier tier) {
        // These lists are a fixed two-recipe-depth expansion of GregTech 8.0.0 recipes.
        for (String circuit : tier.circuitItemIds) {
            addRegistryItem(candidates, circuit);
        }
        for (String component : COMPONENT_SUFFIXES) {
            addRegistryItem(candidates, tier.id + "_" + component);
        }
        for (String material : tier.expandedMaterialItemIds) {
            addRegistryItem(candidates, material);
        }
    }

    private static void addRegistryItem(Set<Item> candidates, String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(GREGTECH_NAMESPACE, path);
        Item item = BuiltInRegistries.ITEM.get(id);
        if (id.equals(BuiltInRegistries.ITEM.getKey(item))) {
            candidates.add(item);
        }
    }

    /** Voltage tiers with hard-coded GregTech 8.0.0 circuits and two-level recipe ingredients. */
    public enum VoltageTier {
        ULV("ulv",
                new String[]{"vacuum_tube", "nand_chip"},
                new String[]{
                        "glass_tube", "resistor", "resin_circuit_board", "resin_printed_circuit_board",
                        "copper_single_wire", "red_alloy_single_wire", "annealed_copper_single_wire",
                        "copper_foil", "red_alloy_foil", "steel_bolt", "rubber_plate",
                        "wood_dust", "copper_dust", "red_alloy_dust", "carbon_dust"
                }),
        LV("lv",
                new String[]{"basic_electronic_circuit", "basic_integrated_circuit", "microchip_processor"},
                new String[]{
                        "vacuum_tube", "resistor", "capacitor", "diode", "transistor", "ilc_chip",
                        "resin_circuit_board", "resin_printed_circuit_board", "phenolic_circuit_board",
                        "tin_single_cable", "copper_single_wire", "annealed_copper_single_wire",
                        "steel_rod", "iron_rod", "magnetic_steel_rod", "steel_plate", "rubber_plate",
                        "bronze_small_fluid_pipe", "small_steel_gear", "steel_ring", "steel_screw",
                        "copper_foil", "silver_foil", "fine_red_alloy_wire", "fine_electrum_wire",
                        "glass_tube", "carbon_dust", "red_alloy_dust", "silicon_wafer", "ilc_wafer"
                }),
        MV("mv",
                new String[]{"good_electronic_circuit", "good_integrated_circuit", "micro_processor"},
                new String[]{
                        "resistor", "capacitor", "diode", "transistor", "smd_resistor", "smd_capacitor",
                        "smd_diode", "smd_transistor", "cpu_chip", "ram_chip", "ilc_chip", "simple_soc",
                        "phenolic_circuit_board", "phenolic_printed_circuit_board", "plastic_circuit_board",
                        "copper_single_cable", "cupronickel_double_wire", "aluminium_rod", "magnetic_steel_rod",
                        "aluminium_plate", "rubber_plate", "steel_small_fluid_pipe", "small_aluminium_gear",
                        "copper_foil", "gold_foil", "fine_silver_wire", "fine_electrum_wire",
                        "silicon_wafer", "cpu_wafer", "ram_wafer", "ilc_wafer", "simple_soc_wafer"
                }),
        HV("hv",
                new String[]{"advanced_integrated_circuit", "micro_processor_assembly", "nano_processor"},
                new String[]{
                        "smd_resistor", "smd_capacitor", "smd_diode", "smd_transistor", "smd_inductor",
                        "cpu_chip", "ram_chip", "nano_cpu_chip", "simple_soc", "soc",
                        "plastic_circuit_board", "plastic_printed_circuit_board", "epoxy_circuit_board",
                        "gold_single_cable", "silver_double_cable", "electrum_double_wire",
                        "stainless_steel_rod", "magnetic_steel_rod", "stainless_steel_plate", "rubber_plate",
                        "stainless_steel_small_fluid_pipe", "small_stainless_steel_gear",
                        "copper_foil", "gold_foil", "fine_platinum_wire", "fine_electrum_wire",
                        "phosphorus_wafer", "cpu_wafer", "ram_wafer", "nano_cpu_wafer", "soc_wafer"
                }),
        EV("ev",
                new String[]{"micro_processor_computer", "nano_processor_assembly", "quantum_processor"},
                new String[]{
                        "smd_resistor", "smd_capacitor", "smd_diode", "smd_transistor", "smd_inductor",
                        "cpu_chip", "ram_chip", "nano_cpu_chip", "qbit_cpu_chip", "soc", "advanced_soc",
                        "plastic_printed_circuit_board", "epoxy_circuit_board", "epoxy_printed_circuit_board",
                        "aluminium_single_cable", "aluminium_double_cable", "kanthal_double_wire",
                        "titanium_rod", "magnetic_neodymium_rod", "titanium_plate", "silicone_rubber_plate",
                        "titanium_small_fluid_pipe", "small_titanium_gear", "titanium_ring", "titanium_screw",
                        "annealed_copper_foil", "platinum_foil", "fine_platinum_wire", "fine_niobium_titanium_wire",
                        "phosphorus_wafer", "nano_cpu_wafer", "qbit_cpu_wafer", "soc_wafer", "advanced_soc_wafer"
                }),
        IV("iv",
                new String[]{"micro_processor_mainframe", "nano_processor_computer", "quantum_processor_assembly", "crystal_processor"},
                new String[]{
                        "advanced_smd_resistor", "advanced_smd_capacitor", "advanced_smd_diode",
                        "advanced_smd_transistor", "advanced_smd_inductor", "ram_chip", "nano_cpu_chip",
                        "qbit_cpu_chip", "advanced_soc", "highly_advanced_soc", "crystal_cpu", "crystal_soc",
                        "epoxy_printed_circuit_board", "fiber_reinforced_circuit_board",
                        "fiber_reinforced_printed_circuit_board", "tungsten_single_cable", "tungsten_double_cable",
                        "graphene_double_wire", "tungsten_steel_rod", "magnetic_neodymium_rod",
                        "tungsten_steel_plate", "silicone_rubber_plate", "tungsten_steel_small_fluid_pipe",
                        "small_tungsten_steel_gear", "tungsten_steel_ring", "tungsten_steel_screw",
                        "platinum_foil", "palladium_foil", "fine_platinum_wire", "fine_niobium_titanium_wire",
                        "naquadah_wafer", "nano_cpu_wafer", "qbit_cpu_wafer", "advanced_soc_wafer",
                        "raw_crystal_chip", "raw_crystal_chip_parts", "engraved_crystal_chip"
                });

        private final String id;
        private final String[] circuitItemIds;
        private final String[] expandedMaterialItemIds;

        VoltageTier(String id, String[] circuitItemIds, String[] expandedMaterialItemIds) {
            this.id = id;
            this.circuitItemIds = circuitItemIds;
            this.expandedMaterialItemIds = expandedMaterialItemIds;
        }
    }
}
