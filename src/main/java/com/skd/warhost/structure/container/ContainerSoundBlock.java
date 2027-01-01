package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.tile.TileSoundBlock;
import com.skd.warhost.structure.util.BlockSongPlayData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** Sound block tune editor (1.12 ContainerSoundBlock). */
public class ContainerSoundBlock extends ContainerTileBase<TileSoundBlock> {
    private static final String TUNE_DATA_TAG = "tuneData";
    public BlockSongPlayData data;

    public ContainerSoundBlock(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerSoundBlock(int containerId, Inventory inventory, BlockPos pos) {
        super(AWStructureMenus.SOUND_BLOCK.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                com.skd.warhost.core.Registration.SOUND_BLOCK.get());
        data = tileEntity.getSongs();
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.put(TUNE_DATA_TAG, data.writeToNBT(new CompoundTag()));
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(TUNE_DATA_TAG)) {
            tileEntity.getSongs().readFromNBT(tag.getCompound(TUNE_DATA_TAG));
            data = tileEntity.getSongs();
        }
        if (!player.level().isClientSide()) {
            tileEntity.resetStateValues();
            tileEntity.setChanged();
            BlockTools.notifyBlockUpdate(tileEntity);
        }
        refreshGui();
    }

    public void sendTuneDataToServer(Player player) {
        if (player.level().isClientSide()) {
            CompoundTag tag = new CompoundTag();
            tag.put(TUNE_DATA_TAG, data.writeToNBT(new CompoundTag()));
            sendDataToServer(tag);
        }
    }
}
