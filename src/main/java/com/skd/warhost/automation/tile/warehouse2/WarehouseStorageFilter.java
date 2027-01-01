package com.skd.warhost.automation.tile.warehouse2;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** 1.12 WarehouseStorageFilter. */
public class WarehouseStorageFilter {
    private static final String ITEM_TAG = "item";

    private ItemStack filter = ItemStack.EMPTY;

    public WarehouseStorageFilter() {
    }

    public WarehouseStorageFilter(ItemStack filter) {
        this.filter = filter.copy();
    }

    public ItemStack getFilterItem() {
        return filter;
    }

    public void setFilterItem(ItemStack filter) {
        this.filter = filter.copy();
    }

    public ItemStack getFilter() {
        return filter;
    }

    public void setFilter(ItemStack filter) {
        setFilterItem(filter);
    }

    public boolean matches(ItemStack stack) {
        return filter.isEmpty() || ItemStack.isSameItemSameComponents(filter, stack);
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (!filter.isEmpty()) {
            tag.put(ITEM_TAG, filter.save(provider));
        }
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        filter = tag.contains(ITEM_TAG) ? ItemStack.parseOptional(provider, tag.getCompound(ITEM_TAG)) : ItemStack.EMPTY;
    }
}
