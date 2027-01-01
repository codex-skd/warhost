package com.skd.warhost.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

public final class Config {
    public static final ForgeConfigSpec SERVER_SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_WORLD_GEN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STRUCTURE_GENERATION;
    public static final ForgeConfigSpec.BooleanValue ENABLE_TOWN_GENERATION;
    public static final ForgeConfigSpec.DoubleValue RANDOM_GENERATION_CHANCE;
    public static final ForgeConfigSpec.DoubleValue CHUNK_CLUSTER_VALUE;
    public static final ForgeConfigSpec.IntValue SPAWN_PROTECTION_RANGE;
    public static final ForgeConfigSpec.IntValue TOWN_CLOSEST_DISTANCE;
    public static final ForgeConfigSpec.DoubleValue TOWN_GENERATION_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> SKIPPABLE_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_BLOCKS;

    // Core module options (1.12 AWCoreStatics).
    public static final ForgeConfigSpec.BooleanValue DEBUG;
    public static final ForgeConfigSpec.BooleanValue FIRE_BLOCK_BREAK_EVENTS;
    public static final ForgeConfigSpec.BooleanValue INCLUDE_RESEARCH_IN_CHESTS;
    public static final ForgeConfigSpec.DoubleValue ENERGY_PER_WORK_UNIT;
    public static final ForgeConfigSpec.DoubleValue ENERGY_PER_RESEARCH_UNIT;
    public static final ForgeConfigSpec.BooleanValue USE_RESEARCH_SYSTEM;
    public static final ForgeConfigSpec.BooleanValue ENABLE_RESEARCH_RESOURCE_USE;
    public static final ForgeConfigSpec.DoubleValue RESEARCH_PER_TICK;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("world_gen");
        ENABLE_WORLD_GEN = builder.comment("Enable world generation entirely.")
                .define("enable_world_generation", true);
        ENABLE_STRUCTURE_GENERATION = builder.comment("Enable random structure generation.")
                .define("enable_structure_generation", true);
        ENABLE_TOWN_GENERATION = builder.comment("Enable town generation.")
                .define("enable_town_generation", true);
        RANDOM_GENERATION_CHANCE = builder.comment("Chance per chunk to attempt structure generation. Values above 1 attempt every chunk.")
                .defineInRange("random_generation_chance", 0.075, 0.0, Double.MAX_VALUE);
        CHUNK_CLUSTER_VALUE = builder.comment("Base cluster value granted per territory chunk.")
                .defineInRange("chunk_cluster_value", 1.0, 0.0, Double.MAX_VALUE);
        SPAWN_PROTECTION_RANGE = builder.comment("Radius around spawn excluded from random structure generation.")
                .defineInRange("spawn_protection_radius", 400, 0, Integer.MAX_VALUE);
        TOWN_CLOSEST_DISTANCE = builder.comment("Minimum distance between towns, in blocks.")
                .defineInRange("town_min_distance", 90 * 16, 0, Integer.MAX_VALUE);
        TOWN_GENERATION_CHANCE = builder.comment("Chance per chunk to attempt town generation. Values above 1 attempt every chunk.")
                .defineInRange("town_generation_chance", 0.125, 0.0, Double.MAX_VALUE);
        SKIPPABLE_BLOCKS = builder.comment("Additional blocks treated as skippable during world-gen ground detection.")
                .<String>defineListAllowEmpty("skippable_blocks", defaultSkippableBlocks(),
                        o -> o instanceof String s && ResourceLocation.tryParse(s) != null);
        TARGET_BLOCKS = builder.comment("Additional blocks valid as structure spawn targets.")
                .<String>defineListAllowEmpty("target_blocks", defaultTargetBlocks(),
                        o -> o instanceof String s && ResourceLocation.tryParse(s) != null);
        builder.pop();

        builder.push("core");
        DEBUG = builder.comment("Enable extra debug console output and runtime checks.",
                        "Can degrade performance if left on and lead to large log files.")
                .define("debug_output", false);
        FIRE_BLOCK_BREAK_EVENTS = builder.comment("Fire Block Break Events. If set to false, block-break events will not be posted for any operations,",
                        "effectively negating any block-protection mods/mechanisms in place on the server.")
                .define("fire_block_break_events", true);
        INCLUDE_RESEARCH_IN_CHESTS = builder.comment("Include Research In Dungeon Loot Chests. If set to true, Research Note items will be added to dungeon-chest loot tables.")
                .define("include_research_in_chests", true);
        ENERGY_PER_WORK_UNIT = builder.comment("Energy Per Work Unit. Default = 50.",
                        "How much Torque energy is generated per worker work tick.")
                .defineInRange("energy_per_work_unit", 50D, 0D, Double.MAX_VALUE);
        ENERGY_PER_RESEARCH_UNIT = builder.comment("Energy Per Research Unit. Default = 1.",
                        "How much energy is consumed per research tick. Setting to 0 removes the energy requirement.")
                .defineInRange("energy_used_per_research_tick", 1D, 0D, Double.MAX_VALUE);
        USE_RESEARCH_SYSTEM = builder.comment("If set to false, the research system is disabled and all recipes are available.")
                .define("use_research_system", true);
        ENABLE_RESEARCH_RESOURCE_USE = builder.comment("If set to false, the research system will not use resources for research.")
                .define("use_research_resources", true);
        RESEARCH_PER_TICK = builder.comment("Research progress per tick. Default = 1.")
                .defineInRange("research_per_tick", 1D, 0D, Double.MAX_VALUE);
        builder.pop();

        SERVER_SPEC = builder.build();
    }

    private static List<String> defaultSkippableBlocks() {
        List<String> blocks = new ArrayList<>();
        blocks.add("minecraft:snow");
        blocks.add("minecraft:vine");
        blocks.add("minecraft:cactus");
        blocks.add("minecraft:melon");
        blocks.add("minecraft:pumpkin");
        return blocks;
    }

    private static List<String> defaultTargetBlocks() {
        List<String> blocks = new ArrayList<>();
        blocks.add("minecraft:snow");
        blocks.add("minecraft:snow_block");
        blocks.add("minecraft:ice");
        blocks.add("minecraft:water");
        blocks.add("minecraft:clay");
        blocks.add("minecraft:mycelium");
        blocks.add("minecraft:stone");
        blocks.add("minecraft:grass_block");
        blocks.add("minecraft:dirt");
        blocks.add("minecraft:sand");
        blocks.add("minecraft:gravel");
        blocks.add("minecraft:sandstone");
        return blocks;
    }

    private Config() {
    }
}
