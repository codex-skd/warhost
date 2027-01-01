package com.skd.warhost.core;

import com.skd.warhost.core.config.compat.BooleanValue;
import com.skd.warhost.core.config.compat.DoubleValue;
import com.skd.warhost.core.config.compat.IntValue;
import com.skd.warhost.core.config.compat.JsonConfigSpec;
import com.skd.warhost.core.config.compat.ListValue;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class Config {
    public static final JsonConfigSpec SERVER_SPEC;

    public static final BooleanValue ENABLE_WORLD_GEN;
    public static final BooleanValue ENABLE_STRUCTURE_GENERATION;
    public static final BooleanValue ENABLE_TOWN_GENERATION;
    public static final DoubleValue RANDOM_GENERATION_CHANCE;
    public static final DoubleValue CHUNK_CLUSTER_VALUE;
    public static final IntValue SPAWN_PROTECTION_RANGE;
    public static final IntValue TOWN_CLOSEST_DISTANCE;
    public static final DoubleValue TOWN_GENERATION_CHANCE;
    public static final ListValue SKIPPABLE_BLOCKS;
    public static final ListValue TARGET_BLOCKS;

    // Core module options (1.12 AWCoreStatics).
    public static final BooleanValue DEBUG;
    public static final BooleanValue FIRE_BLOCK_BREAK_EVENTS;
    public static final BooleanValue INCLUDE_RESEARCH_IN_CHESTS;
    public static final DoubleValue ENERGY_PER_WORK_UNIT;
    public static final DoubleValue ENERGY_PER_RESEARCH_UNIT;
    public static final BooleanValue USE_RESEARCH_SYSTEM;
    public static final BooleanValue ENABLE_RESEARCH_RESOURCE_USE;
    public static final DoubleValue RESEARCH_PER_TICK;

    static {
        JsonConfigSpec builder = new JsonConfigSpec("warhost-server");

        builder.push("world_gen");
        // Enable world generation entirely.
        ENABLE_WORLD_GEN = builder.defineBoolean("enable_world_generation", true);
        // Enable random structure generation.
        ENABLE_STRUCTURE_GENERATION = builder.defineBoolean("enable_structure_generation", true);
        // Enable town generation.
        ENABLE_TOWN_GENERATION = builder.defineBoolean("enable_town_generation", true);
        // Chance per chunk to attempt structure generation. Values above 1 attempt every chunk.
        RANDOM_GENERATION_CHANCE = builder.defineInRange("random_generation_chance", 0.075, 0.0, Double.MAX_VALUE);
        // Base cluster value granted per territory chunk.
        CHUNK_CLUSTER_VALUE = builder.defineInRange("chunk_cluster_value", 1.0, 0.0, Double.MAX_VALUE);
        // Radius around spawn excluded from random structure generation.
        SPAWN_PROTECTION_RANGE = builder.defineInRange("spawn_protection_radius", 400, 0, Integer.MAX_VALUE);
        // Minimum distance between towns, in blocks.
        TOWN_CLOSEST_DISTANCE = builder.defineInRange("town_min_distance", 90 * 16, 0, Integer.MAX_VALUE);
        // Chance per chunk to attempt town generation. Values above 1 attempt every chunk.
        TOWN_GENERATION_CHANCE = builder.defineInRange("town_generation_chance", 0.125, 0.0, Double.MAX_VALUE);
        // Additional blocks treated as skippable during world-gen ground detection.
        SKIPPABLE_BLOCKS = builder.defineStringList("skippable_blocks", defaultSkippableBlocks(),
                s -> ResourceLocation.tryParse(s) != null);
        // Additional blocks valid as structure spawn targets.
        TARGET_BLOCKS = builder.defineStringList("target_blocks", defaultTargetBlocks(),
                s -> ResourceLocation.tryParse(s) != null);
        builder.pop();

        builder.push("core");
        // Enable extra debug console output and runtime checks.
        // Can degrade performance if left on and lead to large log files.
        DEBUG = builder.defineBoolean("debug_output", false);
        // Fire Block Break Events. If set to false, block-break events will not be posted for any operations,
        // effectively negating any block-protection mods/mechanisms in place on the server.
        FIRE_BLOCK_BREAK_EVENTS = builder.defineBoolean("fire_block_break_events", true);
        // Include Research In Dungeon Loot Chests. If set to true, Research Note items will be added to dungeon-chest loot tables.
        INCLUDE_RESEARCH_IN_CHESTS = builder.defineBoolean("include_research_in_chests", true);
        // Energy Per Work Unit. Default = 50.
        // How much Torque energy is generated per worker work tick.
        ENERGY_PER_WORK_UNIT = builder.defineInRange("energy_per_work_unit", 50D, 0D, Double.MAX_VALUE);
        // Energy Per Research Unit. Default = 1.
        // How much energy is consumed per research tick. Setting to 0 removes the energy requirement.
        ENERGY_PER_RESEARCH_UNIT = builder.defineInRange("energy_used_per_research_tick", 1D, 0D, Double.MAX_VALUE);
        // If set to false, the research system is disabled and all recipes are available.
        USE_RESEARCH_SYSTEM = builder.defineBoolean("use_research_system", true);
        // If set to false, the research system will not use resources for research.
        ENABLE_RESEARCH_RESOURCE_USE = builder.defineBoolean("use_research_resources", true);
        // Research progress per tick. Default = 1.
        RESEARCH_PER_TICK = builder.defineInRange("research_per_tick", 1D, 0D, Double.MAX_VALUE);
        builder.pop();

        SERVER_SPEC = builder;
    }

    public static void load() {
        SERVER_SPEC.load();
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
