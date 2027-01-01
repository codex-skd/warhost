package com.skd.warhost.npc.trade;

import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;

public class POTrade extends Trade {
    private NonNullList<ItemStack> compactInput = NonNullList.create();
    private NonNullList<ItemStack> compactOutput = NonNullList.create();

    @Override
    public void setInputStack(int index, ItemStack stack) {
        super.setInputStack(index, stack);
        updateCompactInput();
    }

    @Override
    public void setOutputStack(int index, ItemStack stack) {
        super.setOutputStack(index, stack);
        updateCompactOutput();
    }

    private void updateCompactInput() {
        NonNullList<ItemStack> list = NonNullList.create();
        for (ItemStack temp : input) {
            if (!temp.isEmpty()) {
                list.add(temp.copy());
            }
        }
        compactInput = NonNullList.create();
        InventoryTools.compactStackList(list).forEach(compactInput::add);
    }

    private void updateCompactOutput() {
        NonNullList<ItemStack> list = NonNullList.create();
        for (ItemStack temp : output) {
            if (!temp.isEmpty()) {
                list.add(temp.copy());
            }
        }
        compactOutput = NonNullList.create();
        InventoryTools.compactStackList(list).forEach(compactOutput::add);
    }

    public boolean isAvailable(IItemHandler storage) {
        for (ItemStack stack : compactOutput) {
            if (InventoryTools.getCountOf(storage, stack) < stack.getCount()) {
                return false;
            }
        }
        return InventoryTools.canInventoryHold(storage, compactInput);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        super.readFromNBT(tag);
        updateCompactInput();
        updateCompactOutput();
    }
}
