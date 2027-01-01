package com.skd.warhost.core.inventory.compat;

import net.minecraft.world.item.ItemStack;

public class CombinedInvWrapper implements IItemHandlerModifiable {
    private final IItemHandlerModifiable[] handlers;
    private final int[] slotOffsets;

    public CombinedInvWrapper(IItemHandlerModifiable... handlers) {
        this.handlers = handlers.clone();
        this.slotOffsets = new int[handlers.length + 1];
        for (int i = 0; i < handlers.length; i++) {
            slotOffsets[i + 1] = slotOffsets[i] + handlers[i].getSlots();
        }
    }

    @Override
    public int getSlots() {
        return slotOffsets[slotOffsets.length - 1];
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        Slot mapped = mapSlot(slot);
        return handlers[mapped.handler()].getStackInSlot(mapped.slot());
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        Slot mapped = mapSlot(slot);
        return handlers[mapped.handler()].insertItem(mapped.slot(), stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        Slot mapped = mapSlot(slot);
        return handlers[mapped.handler()].extractItem(mapped.slot(), amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        Slot mapped = mapSlot(slot);
        return handlers[mapped.handler()].getSlotLimit(mapped.slot());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        Slot mapped = mapSlot(slot);
        return handlers[mapped.handler()].isItemValid(mapped.slot(), stack);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        Slot mapped = mapSlot(slot);
        handlers[mapped.handler()].setStackInSlot(mapped.slot(), stack);
    }

    private Slot mapSlot(int slot) {
        if (slot < 0 || slot >= getSlots()) {
            throw new IndexOutOfBoundsException("Slot " + slot + " not in valid range - [0," + getSlots() + ")");
        }
        for (int i = 0; i < handlers.length; i++) {
            if (slot < slotOffsets[i + 1]) {
                return new Slot(i, slot - slotOffsets[i]);
            }
        }
        throw new IndexOutOfBoundsException("Slot " + slot);
    }

    private record Slot(int handler, int slot) {
    }
}
