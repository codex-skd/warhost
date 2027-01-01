package com.skd.warhost.core.container;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.init.AWCoreItems;
import com.skd.warhost.core.util.EntityTools;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerInfoTool extends ContainerBase {
    private final ItemStack infoTool;

    public ContainerInfoTool(int containerId, Inventory inventory) {
        super(Registration.INFO_TOOL_MENU.get(), inventory.player, containerId, ContainerLevelAccess.NULL, null);
        InteractionHand hand = EntityTools.getHandHoldingItem(inventory.player, AWCoreItems.INFO_TOOL.get());
        this.infoTool = hand == null ? ItemStack.EMPTY : inventory.player.getItemInHand(hand);
        addPlayerSlots(8);
    }

    public void printItemInfo(int slotId) {
        if (slotId >= 0 && slotId < this.slots.size()) {
            ItemStack stack = this.slots.get(slotId).getItem();
            if (!stack.isEmpty() && !infoTool.isEmpty() && infoTool.getItem() instanceof com.skd.warhost.core.item.ItemInfoTool tool) {
                tool.printItemInfo(player, infoTool, stack);
            }
        }
    }
}
