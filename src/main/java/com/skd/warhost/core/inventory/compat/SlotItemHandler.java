package com.skd.warhost.core.inventory.compat;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotItemHandler extends Slot {
    private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
    private final IItemHandler itemHandler;
    protected final int index;

    public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(EMPTY_INVENTORY, index, xPosition, yPosition);
        this.itemHandler = itemHandler;
        this.index = index;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return itemHandler.isItemValid(this.index, stack);
    }

    @Override
    public ItemStack getItem() {
        return itemHandler.getStackInSlot(this.index);
    }

    @Override
    public void set(ItemStack stack) {
        ((IItemHandlerModifiable) itemHandler).setStackInSlot(this.index, stack);
        setChanged();
    }

    @Override
    public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {
    }

    @Override
    public int getMaxStackSize() {
        return itemHandler.getSlotLimit(this.index);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        int maxInput = stack.getMaxStackSize();
        ItemStack maxAdd = stack.copy();
        maxAdd.setCount(maxInput);
        ItemStack current = itemHandler.getStackInSlot(this.index);
        if (itemHandler instanceof IItemHandlerModifiable modifiable) {
            modifiable.setStackInSlot(this.index, ItemStack.EMPTY);
            ItemStack remainder = itemHandler.insertItem(this.index, maxAdd, true);
            modifiable.setStackInSlot(this.index, current);
            return maxInput - remainder.getCount();
        } else {
            ItemStack remainder = itemHandler.insertItem(this.index, maxAdd, true);
            return current.getCount() + maxInput - remainder.getCount();
        }
    }

    @Override
    public boolean mayPickup(Player player) {
        return !itemHandler.extractItem(this.index, 1, true).isEmpty();
    }

    @Override
    public ItemStack remove(int amount) {
        return itemHandler.extractItem(this.index, amount, false);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }
}
