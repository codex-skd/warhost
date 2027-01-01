package com.skd.warhost.automation.tile;

import com.skd.warhost.core.tile.IBlockBreakHandler;
import com.skd.warhost.core.tile.TileUpdatable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 TileChunkLoaderSimple; Forge chunk tickets replaced with ServerLevel forced chunks. */
public class TileChunkLoaderSimple extends TileUpdatable implements IBlockBreakHandler {
    private static final String INITIALISED_TAG = "initialised";

    protected boolean initialised;

    public TileChunkLoaderSimple(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileChunkLoaderSimple(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.CHUNK_LOADER_SIMPLE_BE.get(), pos, state);
    }

    public void tick() {
        if (level == null || level.isClientSide() || initialised || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        forceChunks(serverLevel);
        initialised = true;
        setChanged();
    }

    protected void forceChunks(ServerLevel level) {
        int cx = worldPosition.getX() >> 4;
        int cz = worldPosition.getZ() >> 4;
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(level, worldPosition, new ChunkPos(x, z), true);
            }
        }
    }

    protected void releaseChunks(ServerLevel level) {
        int cx = worldPosition.getX() >> 4;
        int cz = worldPosition.getZ() >> 4;
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(level, worldPosition, new ChunkPos(x, z), false);
            }
        }
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (level instanceof ServerLevel serverLevel) {
            releaseChunks(serverLevel);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(INITIALISED_TAG, initialised);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        initialised = tag.getBoolean(INITIALISED_TAG);
    }
}
