package com.skd.warhost.core.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class InventorySlotlessBasic {
    private final int totalSize;
    private int currentSize;
    private final ItemQuantityMap itemMap = new ItemQuantityMap();

    public InventorySlotlessBasic(int totalSize) {
        this.totalSize = totalSize;
    }

    public void getItems(ItemQuantityMap map) {
        map.addAll(itemMap);
    }

    public int getQuantityStored(ItemStack filter) {
        return itemMap.getCount(filter);
    }

    public int getAvailableSpaceFor(ItemStack filter) {
        return totalSize - currentSize;
    }

    public int extractItem(ItemStack filter, int amount) {
        if (amount <= 0 || filter.isEmpty()) {
            return 0;
        }
        int count = itemMap.getCount(filter);
        amount = Math.min(amount, count);
        itemMap.decreaseCount(filter, amount);
        currentSize -= amount;
        return amount;
    }

    public int insertItem(ItemStack filter, int amount) {
        if (amount <= 0 || filter.isEmpty()) {
            return 0;
        }
        if (amount > (totalSize - currentSize)) {
            amount = totalSize - currentSize;
        }
        itemMap.addCount(filter, amount);
        currentSize += amount;
        return amount;
    }

    public void readFromNBT(CompoundTag tag) {
        itemMap.readFromNBT(tag.getCompound("itemMap"));
        currentSize = itemMap.getTotalItemCount();
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.put("itemMap", itemMap.writeToNBT(new CompoundTag()));
        return tag;
    }
}
