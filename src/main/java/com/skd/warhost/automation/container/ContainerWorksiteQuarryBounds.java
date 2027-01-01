package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.quarry.WorksiteQuarry;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.interfaces.IBoundedSite;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** 1.12 ContainerWorksiteQuarryBounds. */
public class ContainerWorksiteQuarryBounds extends ContainerTileBase<WorksiteQuarry> {
    public int maxHeight;

    public ContainerWorksiteQuarryBounds(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteQuarryBounds(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_QUARRY_BOUNDS.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        maxHeight = tileEntity.height;
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("height", maxHeight);
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        maxHeight = tag.getInt("height");
        if (tag.contains("guiClosed")) {
            getWorksite().onBoundsAdjusted();
            getWorksite().onPostBoundsAdjusted();
            BlockTools.notifyBlockUpdate(player.level(), getPos());
        }
        if (!player.level().isClientSide()) {
            tileEntity.height = maxHeight;
            tileEntity.setChanged();
        }
        refreshGui();
    }

    public void sendSettingsToServer() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("height", maxHeight);
        sendDataToServer(tag);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (maxHeight != tileEntity.height) {
            maxHeight = tileEntity.height;
            sendInitData();
        }
    }

    public void onClose(boolean boundsAdjusted) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("guiClosed", true);
        if (boundsAdjusted) {
            tag.putInt("height", maxHeight);
        }
        sendDataToServer(tag);
    }

    public BlockPos getPos() {
        return tileEntity.getBlockPos();
    }

    public int getX() {
        return getPos().getX();
    }

    public int getY() {
        return getPos().getY();
    }

    public int getZ() {
        return getPos().getZ();
    }

    public IBoundedSite getWorksite() {
        return tileEntity;
    }
}
