package com.skd.warhost.automation.chunkloader;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/** Chunk-forcing facade used by the chunk loader blocks. */
public final class ChunkLoader {
    public static void forceChunk(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            AWChunkLoader.forceChunk(serverLevel, pos, new ChunkPos(pos), true);
        }
    }

    public static void unforceChunk(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            AWChunkLoader.forceChunk(serverLevel, pos, new ChunkPos(pos), false);
        }
    }

    private ChunkLoader() {
    }
}
