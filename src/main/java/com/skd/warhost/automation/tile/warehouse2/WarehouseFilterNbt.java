package com.skd.warhost.automation.tile.warehouse2;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** Serialization helpers shared by the warehouse filters. */
public final class WarehouseFilterNbt {
    private WarehouseFilterNbt() {
    }

    public static ListTag writeStorageFilters(List<WarehouseStorageFilter> filters, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (WarehouseStorageFilter filter : filters) {
            list.add(filter.serializeNBT(provider));
        }
        return list;
    }

    public static List<WarehouseStorageFilter> readStorageFilters(CompoundTag tag, String key, HolderLookup.Provider provider) {
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        List<WarehouseStorageFilter> filters = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            WarehouseStorageFilter filter = new WarehouseStorageFilter();
            filter.deserializeNBT(provider, list.getCompound(i));
            filters.add(filter);
        }
        return filters;
    }

    public static ListTag writeInterfaceFilters(List<WarehouseInterfaceFilter> filters, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (WarehouseInterfaceFilter filter : filters) {
            list.add(filter.serializeNBT(provider));
        }
        return list;
    }

    public static List<WarehouseInterfaceFilter> readInterfaceFilters(CompoundTag tag, String key, HolderLookup.Provider provider) {
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        List<WarehouseInterfaceFilter> filters = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            WarehouseInterfaceFilter filter = new WarehouseInterfaceFilter();
            filter.deserializeNBT(provider, list.getCompound(i));
            filters.add(filter);
        }
        return filters;
    }
}
