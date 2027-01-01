package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.core.inventory.ItemQuantityMap;
import net.minecraft.world.item.ItemStack;

public interface IWarehouseStorageTile {
    int getStorageAdditionSize();

    void addItems(ItemQuantityMap map);

    int getQuantityStored(ItemStack filter);

    int getAvailableSpaceFor(ItemStack filter);

    int extractItem(ItemStack filter, int amount);

    int insertItem(ItemStack filter, int amount);
}
