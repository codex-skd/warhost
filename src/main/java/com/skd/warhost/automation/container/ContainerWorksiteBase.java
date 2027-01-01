package com.skd.warhost.automation.container;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

/** 1.12 ContainerWorksiteBase. */
public class ContainerWorksiteBase<T extends WorksiteBounded> extends ContainerTileBase<T> {
    protected static final int LABEL_GAP = 12;

    public int guiHeight;
    public int topLabel;
    public int frontLabel;
    public int bottomLabel;
    public int rearLabel;
    public int leftLabel;
    public int rightLabel;
    public int playerLabel;
    private int tileEntitySlots;

    protected ContainerWorksiteBase(MenuType<?> menuType, Inventory inventory, int containerId, BlockPos pos) {
        super(menuType, inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        int layerY = 8;
        topLabel = layerY;
        layerY += LABEL_GAP;
        addSlots(tileEntity.mainInventory, 8, layerY);
    }

    protected int addSlots(IItemHandler inventory, int xPosStart, int yPosStart) {
        int maxY = 0;
        for (int i = 0; i < inventory.getSlots(); i++) {
            int xPos = xPosStart + (i % 9) * 18;
            int yPos = yPosStart + (i / 9) * 18;
            if (yPos + 18 > maxY) {
                maxY = yPos + 18;
            }
            addSlot(new SlotItemHandler(inventory, i, xPos, yPos));
            tileEntitySlots++;
        }
        return maxY;
    }

    @Override
    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved;
        if (index < tileEntitySlots) {
            moved = moveItemStackTo(stack, tileEntitySlots, tileEntitySlots + playerSlots, false);
        } else {
            moved = moveItemStackTo(stack, 0, tileEntitySlots, true);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }
}
