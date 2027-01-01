package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.quarry.WorksiteQuarry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 ContainerWorksiteQuarry. */
public class ContainerWorksiteQuarry extends ContainerWorksiteBase<WorksiteQuarry> {
    public ContainerWorksiteQuarry(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteQuarry(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_QUARRY.get(), inventory, containerId, pos);
        int layerY = 78;
        playerLabel = layerY;
        layerY += LABEL_GAP;
        guiHeight = addPlayerSlots(layerY) + 8;
    }
}
