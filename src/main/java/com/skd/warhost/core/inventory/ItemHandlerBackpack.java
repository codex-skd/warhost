package com.skd.warhost.core.inventory;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

import java.util.function.Predicate;

/**
 * Item-handler view over a backpack item. The 1.12 implementation derived the slot count from the
 * item damage; 1.21 items are damage-less, so the caller supplies the size.
 */
public class ItemHandlerBackpack implements IItemHandlerModifiable {
    private static final String BACKPACK_ITEMS_TAG = "backpackItems";
    private final ItemStackHandler backpackInventory;
    private final ItemStack backpackStack;

    public ItemHandlerBackpack(ItemStack backpackStack, int slots) {
        this(backpackStack, slots, stack -> true);
    }

    public ItemHandlerBackpack(ItemStack backpackStack, int slots, Predicate<ItemStack> canStore) {
        this.backpackStack = backpackStack;
        this.backpackInventory = new ItemStackHandler(slots) {
            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return canStore.test(stack) ? super.insertItem(slot, stack, simulate) : stack;
            }
        };
        readFromStack();
    }

    @Override
    public int getSlots() {
        return backpackInventory.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return backpackInventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        ItemStack ret = backpackInventory.insertItem(slot, stack, simulate);
        if (ret.getCount() < stack.getCount()) {
            saveToStack();
        }
        return ret;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack ret = backpackInventory.extractItem(slot, amount, simulate);
        if (!ret.isEmpty()) {
            saveToStack();
        }
        return ret;
    }

    @Override
    public int getSlotLimit(int slot) {
        return backpackInventory.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return backpackInventory.isItemValid(slot, stack);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        backpackInventory.setStackInSlot(slot, stack);
        saveToStack();
    }

    private void readFromStack() {
        CompoundTag data = backpackStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (data.contains(BACKPACK_ITEMS_TAG)) {
            backpackInventory.deserializeNBT(RegistryAccess.EMPTY, data.getCompound(BACKPACK_ITEMS_TAG));
        }
    }

    private void saveToStack() {
        CompoundTag invTag = backpackInventory.serializeNBT(RegistryAccess.EMPTY);
        CustomData.update(DataComponents.CUSTOM_DATA, backpackStack, tag -> tag.put(BACKPACK_ITEMS_TAG, invTag));
    }
}
