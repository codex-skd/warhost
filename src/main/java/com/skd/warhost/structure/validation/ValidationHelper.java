package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.worldgen.WorldStructureGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 1.21 replacements for the 1.12 world/material helpers used by the validators.
 */
public final class ValidationHelper {
    public static final int UNLOADED_Y = Integer.MIN_VALUE;

    private ValidationHelper() {
    }

    /**
     * Non-blocking chunk check; validators must never force a synchronous load.
     */
    public static boolean isChunkLoaded(Level level, int x, int z) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
        }
        return true;
    }

    public static boolean isAreaLoaded(Level level, int minX, int minZ, int maxX, int maxZ) {
        if (!(level instanceof ServerLevel)) {
            return true;
        }
        int minChunkX = minX >> 4;
        int maxChunkX = maxX >> 4;
        int minChunkZ = minZ >> 4;
        int maxChunkZ = maxZ >> 4;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!isChunkLoaded(level, chunkX << 4, chunkZ << 4)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Returns {@link #UNLOADED_Y} instead of loading the chunk.
     */
    public static int getTargetY(Level level, int x, int z, boolean skipWater) {
        return getTargetY(level, x, z, skipWater, level.getMaxBuildHeight());
    }

    public static int getTargetY(Level level, int x, int z, boolean skipWater, int startAtY) {
        if (!isChunkLoaded(level, x, z)) {
            return UNLOADED_Y;
        }
        return WorldStructureGenerator.getTargetY(level, x, z, skipWater, startAtY);
    }

    /**
     * 1.12 BlockTools.getTopFilledHeight, clamped to the 1.21 build height.
     */
    public static int getTopFilledHeight(Level level, int x, int z, boolean skippables, int maxY) {
        if (!isChunkLoaded(level, x, z)) {
            return UNLOADED_Y;
        }
        int startY = Math.min(maxY, level.getMaxBuildHeight() - 1);
        for (int y = startY; y >= level.getMinBuildHeight(); y--) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (state.isAir() || (skippables && AWStructureStatics.isSkippable(state))) {
                continue;
            }
            return y;
        }
        return -1;
    }

    public static BlockState getBlockState(Level level, BlockPos pos) {
        if (!isChunkLoaded(level, pos.getX(), pos.getZ())) {
            return null;
        }
        return level.getBlockState(pos);
    }

    public static Holder<Biome> getBiome(Level level, int x, int z) {
        // A3.1 samples at sea level so 1.21's 3D biome source returns the surface biome.
        return level.getBiome(new BlockPos(x, level.getSeaLevel(), z));
    }

    public static boolean isRiverBiome(Level level, int x, int z) {
        return getBiome(level, x, z).is(BiomeTags.IS_RIVER);
    }

    /**
     * 1.12 Biome#topBlock is gone in 1.21; approximate it from the biome tags/key.
     */
    public static BlockState getTopBlockState(Level level, int x, int z) {
        Holder<Biome> biome = getBiome(level, x, z);
        if (biome.is(BiomeTags.IS_NETHER)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_END)) {
            return Blocks.END_STONE.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_BADLANDS)) {
            return Blocks.RED_SAND.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_BEACH)) {
            return Blocks.SAND.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)) {
            return Blocks.GRAVEL.defaultBlockState();
        }
        String path = biome.unwrapKey().map(key -> key.location().getPath()).orElse("");
        if (path.contains("desert")) {
            return Blocks.SAND.defaultBlockState();
        }
        if (path.contains("mushroom")) {
            return Blocks.MYCELIUM.defaultBlockState();
        }
        if (path.contains("stony_shore") || path.contains("stone_shore") || path.contains("stone_beach")) {
            return Blocks.STONE.defaultBlockState();
        }
        return Blocks.GRASS_BLOCK.defaultBlockState();
    }

    /**
     * 1.12 Biome#fillerBlock is gone in 1.21; approximate it from the biome tags/key.
     */
    public static BlockState getFillerBlockState(Level level, int x, int z) {
        Holder<Biome> biome = getBiome(level, x, z);
        if (biome.is(BiomeTags.IS_NETHER)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_END)) {
            return Blocks.END_STONE.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_BADLANDS)) {
            return Blocks.TERRACOTTA.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_BEACH)) {
            return Blocks.SAND.defaultBlockState();
        }
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)) {
            return Blocks.GRAVEL.defaultBlockState();
        }
        String path = biome.unwrapKey().map(key -> key.location().getPath()).orElse("");
        if (path.contains("desert")) {
            return Blocks.SAND.defaultBlockState();
        }
        if (path.contains("stony_shore") || path.contains("stone_shore") || path.contains("stone_beach")) {
            return Blocks.STONE.defaultBlockState();
        }
        return Blocks.DIRT.defaultBlockState();
    }

    public static boolean canSnowAtBody(Level level, BlockPos pos, boolean checkLight) {
        Holder<Biome> biome = level.getBiome(pos);
        if (checkLight) {
            return biome.value().shouldSnow(level, pos);
        }
        return biome.value().coldEnoughToSnow(pos);
    }

    /**
     * 1.12 BlockTools.getAllInBoxTopDown: x fastest, then z, then y from max to min.
     */
    public static Iterable<BlockPos> getAllInBoxTopDown(BlockPos from, BlockPos to) {
        int x1 = Math.min(from.getX(), to.getX());
        int y1 = Math.min(from.getY(), to.getY());
        int z1 = Math.min(from.getZ(), to.getZ());
        int x2 = Math.max(from.getX(), to.getX());
        int y2 = Math.max(from.getY(), to.getY());
        int z2 = Math.max(from.getZ(), to.getZ());

        int xSize = x2 - x1 + 1;
        int ySize = y2 - y1 + 1;
        int zSize = z2 - z1 + 1;
        int total = xSize * ySize * zSize;

        return () -> new Iterator<>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < total;
            }

            @Override
            public BlockPos next() {
                if (index >= total) {
                    throw new NoSuchElementException();
                }
                int x = x1 + index % xSize;
                int z = z1 + (index / xSize) % zSize;
                int y = y2 - index / (xSize * zSize);
                index++;
                return new BlockPos(x, y, z);
            }
        };
    }

    public static boolean isWater(BlockState state) {
        return state.is(Blocks.WATER);
    }

    public static boolean isLava(BlockState state) {
        return state.is(Blocks.LAVA);
    }

    /**
     * 1.12 Material.WATER or Material.ICE.
     */
    public static boolean isWaterMaterial(BlockState state) {
        return state.is(Blocks.WATER) || state.is(BlockTags.ICE);
    }

    public static boolean isLog(BlockState state) {
        return state.is(BlockTags.LOGS);
    }

    public static boolean isLeaves(BlockState state) {
        return state.is(BlockTags.LEAVES);
    }
}
