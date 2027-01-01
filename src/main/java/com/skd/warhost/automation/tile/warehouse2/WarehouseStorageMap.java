package com.skd.warhost.automation.tile.warehouse2;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WarehouseStorageMap {
    private final List<IWarehouseStorageTile> storageTiles = new ArrayList<>();

    public void addStorageTile(IWarehouseStorageTile tile) {
        if (!storageTiles.contains(tile)) {
            storageTiles.add(tile);
        }
    }

    public void removeStorageTile(IWarehouseStorageTile tile) {
        storageTiles.remove(tile);
    }

    public List<IWarehouseStorageTile> getDestinations() {
        return storageTiles;
    }

    public List<IWarehouseStorageTile> getDestinations(ItemStack stack) {
        List<IWarehouseStorageTile> destinations = new ArrayList<>();
        for (IWarehouseStorageTile tile : storageTiles) {
            if (tile.getAvailableSpaceFor(stack) > 0) {
                destinations.add(tile);
            }
        }
        return destinations;
    }

    public void updateTileFilters(IWarehouseStorageTile tile, List<WarehouseStorageFilter> oldFilters, List<WarehouseStorageFilter> newFilters) {
    }
}
