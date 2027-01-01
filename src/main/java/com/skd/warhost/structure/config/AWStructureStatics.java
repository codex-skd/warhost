package com.skd.warhost.structure.config;

import com.skd.warhost.core.Config;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

public final class AWStructureStatics {

    private AWStructureStatics() {
    }

    public static boolean enableWorldGen() {
        return Config.ENABLE_WORLD_GEN.get();
    }

    public static boolean enableStructureGeneration() {
        return Config.ENABLE_STRUCTURE_GENERATION.get();
    }

    public static boolean enableTownGeneration() {
        return Config.ENABLE_TOWN_GENERATION.get();
    }

    public static double randomGenerationChance() {
        return Config.RANDOM_GENERATION_CHANCE.get();
    }

    public static double chunkClusterValue() {
        return Config.CHUNK_CLUSTER_VALUE.get();
    }

    public static int spawnProtectionRange() {
        return Config.SPAWN_PROTECTION_RANGE.get();
    }

    public static int townClosestDistance() {
        return Config.TOWN_CLOSEST_DISTANCE.get();
    }

    public static double townGenerationChance() {
        return Config.TOWN_GENERATION_CHANCE.get();
    }

    public static boolean withinProtectionRange(double distSq) {
        int range = spawnProtectionRange();
        return distSq < (double) range * range;
    }

    public static boolean isSkippable(BlockState state) {
        if (state.isAir()) {
            return true;
        }
        // 1.21 liquids are replaceable, but 1.12 isSkippableMaterial did not treat water/lava as
        // skippable (water was only skipped when the caller passed skipWater=true).
        if (state.is(Blocks.WATER) || state.is(Blocks.LAVA)) {
            return false;
        }
        // 1.12 skipped every block of Material.PLANTS; cover non-replaceable and modded plants.
        if (state.getBlock() instanceof BushBlock) {
            return true;
        }
        if (state.is(BlockTags.FLOWERS) || state.is(BlockTags.SAPLINGS) || state.is(BlockTags.CROPS)) {
            return true;
        }
        if (state.is(Blocks.SUGAR_CANE) || state.is(Blocks.BAMBOO) || state.is(Blocks.BAMBOO_SAPLING)
                || state.is(Blocks.COCOA) || state.is(Blocks.BEE_NEST)) {
            return true;
        }
        // Material.WOOD in 1.12 included huge mushrooms.
        if (state.getBlock() instanceof HugeMushroomBlock) {
            return true;
        }
        if (state.is(Blocks.SNOW)) {
            return true;
        }
        // 1.12 Material.GOURD / Material.CACTUS were always skipped.
        if (state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN) || state.is(Blocks.CARVED_PUMPKIN)
                || state.is(Blocks.JACK_O_LANTERN) || state.is(Blocks.CACTUS)) {
            return true;
        }
        if (state.is(BlockTags.LEAVES)) {
            return true;
        }
        if (state.is(BlockTags.LOGS)) {
            return true;
        }
        if (state.is(BlockTags.LOGS_THAT_BURN)) {
            return true;
        }
        if (state.is(BlockTags.PLANKS)) {
            return true;
        }
        if (state.canBeReplaced()) {
            return true;
        }
        if (state.is(BlockTags.CLIMBABLE)) {
            return true;
        }
        return isListedBlock(state, Config.SKIPPABLE_BLOCKS.get());
    }

    public static boolean isValidTargetBlock(BlockState state) {
        if (state.is(BlockTags.DIRT)) {
            return true;
        }
        if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(BlockTags.STONE_ORE_REPLACEABLES)) {
            return true;
        }
        if (state.is(BlockTags.SAND)) {
            return true;
        }
        if (state.is(BlockTags.SNOW)) {
            return true;
        }
        if (state.is(BlockTags.ICE)) {
            return true;
        }
        if (state.is(Blocks.WATER) || state.is(Blocks.CLAY) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.MYCELIUM) || state.is(Blocks.END_STONE)
                || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE)) {
            return true;
        }
        // 1.12 accepted all of Material.ROCK, GROUND and GRASS as ground.
        if (state.is(Tags.Blocks.ORES) || state.is(Tags.Blocks.STONES) || state.is(Tags.Blocks.COBBLESTONES)) {
            return true;
        }
        if (state.is(BlockTags.TERRACOTTA)) {
            return true;
        }
        if (state.is(Blocks.DIRT_PATH) || state.is(Blocks.FARMLAND)
                || state.is(Blocks.DRIPSTONE_BLOCK) || state.is(Blocks.CALCITE)) {
            return true;
        }
        // Village and crafted blocks (fences, stairs, slabs, doors, chests, torches, composters, hay)
        // are intentionally rejected here so towns do not generate on top of villages.
        return isListedBlock(state, Config.TARGET_BLOCKS.get());
    }

    private static boolean isListedBlock(BlockState state, Iterable<? extends String> list) {
        Block block = state.getBlock();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (id == null) {
            return false;
        }
        String idStr = id.toString();
        for (String entry : list) {
            if (idStr.equals(entry)) {
                return true;
            }
        }
        return false;
    }
}
