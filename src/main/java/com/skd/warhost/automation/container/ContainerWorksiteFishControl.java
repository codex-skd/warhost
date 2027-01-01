package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.WorksiteFishFarm;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** 1.12 ContainerWorksiteFishControl. */
public class ContainerWorksiteFishControl extends ContainerTileBase<WorksiteFishFarm> {
    public boolean harvestFish;
    public boolean harvestInk;

    public ContainerWorksiteFishControl(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteFishControl(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_FISH_CONTROL.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        harvestFish = tileEntity.harvestFish();
        harvestInk = tileEntity.harvestInk();
    }

    @Override
    public void sendInitData() {
        sendDataToClient(writeSettings());
    }

    private CompoundTag writeSettings() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("fish", harvestFish);
        tag.putBoolean("ink", harvestInk);
        return tag;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("fish") && tag.contains("ink")) {
            harvestFish = tag.getBoolean("fish");
            harvestInk = tag.getBoolean("ink");
            if (!player.level().isClientSide()) {
                tileEntity.setHarvest(harvestFish, harvestInk);
            }
        }
        refreshGui();
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (harvestFish != tileEntity.harvestFish() || harvestInk != tileEntity.harvestInk()) {
            sendInitData();
        }
    }

    public void sendSettingsToServer() {
        sendDataToServer(writeSettings());
    }
}
