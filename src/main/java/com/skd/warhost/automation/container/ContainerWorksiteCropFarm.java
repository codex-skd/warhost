package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.farm.WorksiteFarm;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 ContainerWorksiteCropFarm. */
public class ContainerWorksiteCropFarm extends ContainerWorksiteBase<WorksiteFarm> {
    public ContainerWorksiteCropFarm(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteCropFarm(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_CROP_FARM.get(), inventory, containerId, pos);
        int layerY = 78;
        frontLabel = layerY;
        layerY += LABEL_GAP;
        layerY = addSlots(tileEntity.plantableInventory, 8, layerY) + 4;
        bottomLabel = layerY;
        layerY += LABEL_GAP;
        layerY = addSlots(tileEntity.miscInventory, 8, layerY) + 4;
        playerLabel = layerY;
        layerY += LABEL_GAP;
        guiHeight = addPlayerSlots(layerY) + 8;
    }
}
