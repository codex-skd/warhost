package com.skd.warhost.npc.inventory;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.item.ItemUpkeepOrder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;

public class NpcEquipmentHandler implements IItemHandlerModifiable {
    private static final int SIZE_INVENTORY = 8;
    private final NpcBase npc;

    public NpcEquipmentHandler(NpcBase npc) {
        this.npc = npc;
    }

    @Override
    public int getSlots() {
        return SIZE_INVENTORY;
    }

    private int validateSlotIndex(int slot) {
        if (slot < 0 || slot >= SIZE_INVENTORY) {
            throw new IllegalArgumentException("Slot " + slot + " not in valid range - [0," + SIZE_INVENTORY + ")");
        }
        return slot;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return npc.getItemStackFromSlot(validateSlotIndex(slot));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        validateSlotIndex(slot);
        ItemStack existing = npc.getItemStackFromSlot(slot);
        int limit = getStackLimit(slot, stack);

        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(stack, existing)) {
                return stack;
            }
            limit -= existing.getCount();
        }

        if (limit <= 0) {
            return stack;
        }

        boolean reachedLimit = stack.getCount() > limit;

        if (!simulate) {
            if (existing.isEmpty()) {
                npc.setItemStackToSlot(slot, reachedLimit ? stack.copyWithCount(limit) : stack);
            } else {
                existing.grow(reachedLimit ? limit : stack.getCount());
            }
        }

        return reachedLimit ? stack.copyWithCount(stack.getCount() - limit) : ItemStack.EMPTY;
    }

    private int getStackLimit(int slot, ItemStack stack) {
        return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) {
            return ItemStack.EMPTY;
        }

        validateSlotIndex(slot);
        ItemStack existing = npc.getItemStackFromSlot(slot);

        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int toExtract = Math.min(amount, existing.getMaxStackSize());

        if (existing.getCount() <= toExtract) {
            if (!simulate) {
                npc.setItemStackToSlot(slot, ItemStack.EMPTY);
            }
            return existing;
        } else {
            if (!simulate) {
                npc.setItemStackToSlot(slot, existing.copyWithCount(existing.getCount() - toExtract));
            }
            return existing.copyWithCount(toExtract);
        }
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == NpcBase.UPKEEP_SLOT || slot == NpcBase.ORDER_SLOT || slot > 1 && slot < NpcBase.ORDER_SLOT ? 1 : 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (slot == NpcBase.UPKEEP_SLOT) {
            return stack.getItem() instanceof ItemUpkeepOrder;
        } else if (slot == NpcBase.ORDER_SLOT) {
            return npc.isValidOrdersStack(stack);
        } else if (slot > 1 && slot < NpcBase.ORDER_SLOT) {
            net.minecraft.world.item.Equipable equipable = net.minecraft.world.item.Equipable.get(stack);
            return equipable != null && equipable.getEquipmentSlot() == EquipmentSlot.values()[slot];
        }
        return true;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        if (ItemStack.isSameItemSameComponents(npc.getItemStackFromSlot(slot), stack)) {
            return;
        }
        npc.setItemStackToSlot(slot, stack);
    }
}
