package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.TileChunkLoaderDeluxe;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.ChunkPos;

import java.util.HashSet;
import java.util.Set;

/** 1.12 ContainerChunkLoaderDeluxe. */
public class ContainerChunkLoaderDeluxe extends ContainerTileBase<TileChunkLoaderDeluxe> {
    public Set<ChunkPos> ccipSet = new HashSet<>();

    public ContainerChunkLoaderDeluxe(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerChunkLoaderDeluxe(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.CHUNK_LOADER_DELUXE.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        if (!inventory.player.level().isClientSide()) {
            ccipSet = tileEntity.getForcedChunks();
            tileEntity.addViewer(this);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        tileEntity.removeViewer(this);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("chunkList")) {
            ccipSet.clear();
            ListTag list = tag.getList("chunkList", net.minecraft.nbt.Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag chunkTag = list.getCompound(i);
                ccipSet.add(new ChunkPos(chunkTag.getInt("x"), chunkTag.getInt("z")));
            }
            refreshGui();
        } else if (tag.contains("forced")) {
            ChunkPos chunkPos = new ChunkPos(tag.getInt("x"), tag.getInt("z"));
            tileEntity.addOrRemoveChunk(chunkPos);
        }
    }

    @Override
    public void sendInitData() {
        sendChunkList();
    }

    private void sendChunkList() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ChunkPos chunkPos : ccipSet) {
            CompoundTag chunkTag = new CompoundTag();
            chunkTag.putInt("x", chunkPos.x);
            chunkTag.putInt("z", chunkPos.z);
            list.add(chunkTag);
        }
        tag.put("chunkList", list);
        sendDataToClient(tag);
    }

    public void force(ChunkPos chunkPos) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("forced", true);
        tag.putInt("x", chunkPos.x);
        tag.putInt("z", chunkPos.z);
        sendDataToServer(tag);
    }

    public void onChunkLoaderSetUpdated(Set<ChunkPos> chunks) {
        ccipSet.clear();
        ccipSet.addAll(chunks);
        sendChunkList();
    }
}
