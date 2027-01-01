package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.WorksiteAnimalFarm;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** 1.12 ContainerWorksiteAnimalControl. */
public class ContainerWorksiteAnimalControl extends ContainerTileBase<WorksiteAnimalFarm> {
    public int maxPigs;
    public int maxSheep;
    public int maxCows;
    public int maxChickens;

    public ContainerWorksiteAnimalControl(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteAnimalControl(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_ANIMAL_CONTROL.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        maxPigs = tileEntity.maxPigCount;
        maxSheep = tileEntity.maxSheepCount;
        maxCows = tileEntity.maxCowCount;
        maxChickens = tileEntity.maxChickenCount;
    }

    @Override
    public void sendInitData() {
        sendDataToClient(writeSettings());
    }

    private CompoundTag writeSettings() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("pigs", maxPigs);
        tag.putInt("cows", maxCows);
        tag.putInt("sheep", maxSheep);
        tag.putInt("chickens", maxChickens);
        return tag;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        maxCows = tag.getInt("cows");
        maxPigs = tag.getInt("pigs");
        maxChickens = tag.getInt("chickens");
        maxSheep = tag.getInt("sheep");
        if (!player.level().isClientSide()) {
            tileEntity.maxCowCount = maxCows;
            tileEntity.maxPigCount = maxPigs;
            tileEntity.maxChickenCount = maxChickens;
            tileEntity.maxSheepCount = maxSheep;
            tileEntity.setChanged();
        }
        refreshGui();
    }

    public void sendSettingsToServer() {
        sendDataToServer(writeSettings());
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        boolean send = false;
        if (maxPigs != tileEntity.maxPigCount) {
            maxPigs = tileEntity.maxPigCount;
            send = true;
        }
        if (maxChickens != tileEntity.maxChickenCount) {
            maxChickens = tileEntity.maxChickenCount;
            send = true;
        }
        if (maxSheep != tileEntity.maxSheepCount) {
            maxSheep = tileEntity.maxSheepCount;
            send = true;
        }
        if (maxCows != tileEntity.maxCowCount) {
            maxCows = tileEntity.maxCowCount;
            send = true;
        }
        if (send) {
            sendInitData();
        }
    }
}
