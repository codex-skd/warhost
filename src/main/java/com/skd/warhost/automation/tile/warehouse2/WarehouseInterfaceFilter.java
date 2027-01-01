package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** 1.12 WarehouseInterfaceFilter. */
public final class WarehouseInterfaceFilter {
    private static final String FILTER_TAG = "filter";
    private static final String QUANTITY_TAG = "quantity";

    private ItemStack filterItem = ItemStack.EMPTY;
    private int quantity;

    public WarehouseInterfaceFilter() {
    }

    public WarehouseInterfaceFilter(ItemStack filterItem, int quantity) {
        this.filterItem = filterItem.copy();
        this.quantity = quantity;
    }

    public boolean apply(ItemStack item) {
        return InventoryTools.doItemStacksMatchRelaxed(filterItem, item);
    }

    public ItemStack getFilterItem() {
        return filterItem;
    }

    public void setFilterItem(ItemStack item) {
        this.filterItem = item.copy();
    }

    public int getFilterQuantity() {
        return quantity;
    }

    public void setFilterQuantity(int filterQuantity) {
        this.quantity = filterQuantity;
    }

    public ItemStack getFilter() {
        return filterItem;
    }

    public void setFilter(ItemStack filter) {
        setFilterItem(filter);
    }

    public boolean matches(ItemStack stack) {
        return apply(stack);
    }

    public WarehouseInterfaceFilter copy() {
        return new WarehouseInterfaceFilter(filterItem, quantity);
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(QUANTITY_TAG, quantity);
        if (!filterItem.isEmpty()) {
            tag.put(FILTER_TAG, filterItem.save(provider));
        }
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        quantity = tag.getInt(QUANTITY_TAG);
        filterItem = tag.contains(FILTER_TAG) ? ItemStack.parseOptional(provider, tag.getCompound(FILTER_TAG)) : ItemStack.EMPTY;
    }
}
