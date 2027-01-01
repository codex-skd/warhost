package com.skd.warhost.automation.tile;

import com.skd.warhost.core.interfaces.IInteractableTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public class TileChunkLoaderDeluxe extends TileChunkLoaderSimple implements IInteractableTile {
    private static final String CHUNK_LIST_TAG = "chunkList";
    private final Set<ChunkPos> forcedChunks = new HashSet<>();
    private final Set<com.skd.warhost.automation.container.ContainerChunkLoaderDeluxe> viewers = new HashSet<>();

    public TileChunkLoaderDeluxe(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileChunkLoaderDeluxe(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.CHUNK_LOADER_DELUXE_BE.get(), pos, state);
    }

    @Override
    protected void forceChunks(ServerLevel level) {
        ChunkPos own = new ChunkPos(worldPosition);
        com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(level, worldPosition, own, true);
        for (ChunkPos chunkPos : forcedChunks) {
            com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(level, worldPosition, chunkPos, true);
        }
    }

    @Override
    protected void releaseChunks(ServerLevel level) {
        ChunkPos own = new ChunkPos(worldPosition);
        com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(level, worldPosition, own, false);
        for (ChunkPos chunkPos : forcedChunks) {
            com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(level, worldPosition, chunkPos, false);
        }
    }

    public void addOrRemoveChunk(ChunkPos chunkPos) {
        if (level instanceof ServerLevel serverLevel) {
            if (forcedChunks.remove(chunkPos)) {
                com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(serverLevel, worldPosition, chunkPos, false);
            } else {
                forcedChunks.add(chunkPos);
                com.skd.warhost.automation.chunkloader.AWChunkLoader.forceChunk(serverLevel, worldPosition, chunkPos, true);
            }
            setChanged();
            informViewers();
        }
    }

    public void addViewer(com.skd.warhost.automation.container.ContainerChunkLoaderDeluxe viewer) {
        viewers.add(viewer);
    }

    public void removeViewer(com.skd.warhost.automation.container.ContainerChunkLoaderDeluxe viewer) {
        viewers.remove(viewer);
    }

    private void informViewers() {
        for (com.skd.warhost.automation.container.ContainerChunkLoaderDeluxe viewer : viewers) {
            viewer.onChunkLoaderSetUpdated(getForcedChunks());
        }
    }

    public Set<ChunkPos> getForcedChunks() {
        return new HashSet<>(forcedChunks);
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        if (!level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openChunkLoader(player, worldPosition);
        }
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (ChunkPos chunkPos : forcedChunks) {
            CompoundTag chunkTag = new CompoundTag();
            chunkTag.putInt("x", chunkPos.x);
            chunkTag.putInt("z", chunkPos.z);
            list.add(chunkTag);
        }
        tag.put(CHUNK_LIST_TAG, list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        forcedChunks.clear();
        ListTag list = tag.getList(CHUNK_LIST_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag chunkTag = list.getCompound(i);
            forcedChunks.add(new ChunkPos(chunkTag.getInt("x"), chunkTag.getInt("z")));
        }
    }
}
