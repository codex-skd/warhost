package com.skd.warhost.core.inventory.compat;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class InvWrapper implements IItemHandlerModifiable {
    protected final Container inv;

    public InvWrapper(Container inv) {
        this.inv = inv;
    }

    public Container getInv() {
        return inv;
    }

    @Override
    public int getSlots() {
        return inv.getContainerSize();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        validateSlotIndex(slot);
        return inv.getItem(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        validateSlotIndex(slot);
        if (!inv.canPlaceItem(slot, stack)) {
            return stack;
        }

        ItemStack existing = inv.getItem(slot);
        if (!existing.isEmpty() && !ItemHandlerHelper.canItemStacksStack(existing, stack)) {
            return stack;
        }
        int limit = Math.min(getSlotLimit(slot), stack.getMaxStackSize());
        int inserted = Math.min(stack.getCount(), limit - existing.getCount());
        if (inserted <= 0) {
            return stack;
        }
        if (!simulate) {
            if (existing.isEmpty()) {
                inv.setItem(slot, ItemHandlerHelper.copyStackWithSize(stack, inserted));
            } else {
                existing.grow(inserted);
            }
            inv.setChanged();
        }
        return inserted == stack.getCount() ? ItemStack.EMPTY
                : ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - inserted);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        validateSlotIndex(slot);
        ItemStack existing = inv.getItem(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int extracted = Math.min(amount, existing.getCount());
        if (simulate) {
            return ItemHandlerHelper.copyStackWithSize(existing, extracted);
        }
        ItemStack result = inv.removeItem(slot, extracted);
        inv.setChanged();
        return result;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        // Keep the same instance, as NeoForge does: menus hold references to the slot stack.
        inv.setItem(slot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        validateSlotIndex(slot);
        return inv.getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        return inv.canPlaceItem(slot, stack);
    }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= getSlots()) {
            throw new IndexOutOfBoundsException("Slot " + slot + " not in valid range - [0," + getSlots() + ")");
        }
    }
}
