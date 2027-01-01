package com.skd.warhost.structure.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Samples biomes directly from the level's biome source, without loading or generating chunks.
 */
public final class BiomeSampler {
    private BiomeSampler() {
    }

    public static Holder<Biome> getBiome(ServerLevel level, BlockPos pos) {
        return getBiome(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static Holder<Biome> getBiome(ServerLevel level, int x, int y, int z) {
        RandomState randomState = level.getChunkSource().randomState();
        return level.getChunkSource().getGenerator().getBiomeSource()
                .getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), randomState.sampler());
    }

    public static ResourceLocation getBiomeId(ServerLevel level, BlockPos pos) {
        return getBiome(level, pos).unwrapKey().map(key -> key.location()).orElse(null);
    }

    /**
     * Samples at sea level so that the 1.21 3D noise biome source returns the surface biome, matching
     * the 1.12 behaviour where biomes were sampled in 2D (the original passed y = 1).
     */
    public static ResourceLocation getSurfaceBiomeId(ServerLevel level, BlockPos pos) {
        return getBiomeId(level, pos.getX(), level.getSeaLevel(), pos.getZ());
    }

    private static ResourceLocation getBiomeId(ServerLevel level, int x, int y, int z) {
        return getBiome(level, x, y, z).unwrapKey().map(key -> key.location()).orElse(null);
    }
}
