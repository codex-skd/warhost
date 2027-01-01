package com.skd.warhost.core.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ItemQuantityMap {
    private final Map<ItemHashEntry, Integer> map = new HashMap<>();

    public void addAll(ItemQuantityMap incoming) {
        for (ItemHashEntry entry : incoming.map.keySet()) {
            if (map.containsKey(entry)) {
                map.put(entry, map.get(entry) + incoming.getCount(entry));
            } else {
                map.put(entry, incoming.map.get(entry));
            }
        }
    }

    public void removeAll(ItemQuantityMap toRemove) {
        for (ItemHashEntry entry : toRemove.map.keySet()) {
            int currentCount = map.getOrDefault(entry, 0);
            int countToRemove = toRemove.map.get(entry);

            if (countToRemove >= currentCount) {
                remove(entry);
            } else {
                map.put(entry, currentCount - countToRemove);
            }
        }
    }

    public int getCount(ItemHashEntry entry) {
        return map.getOrDefault(entry, 0);
    }

    public int getCount(ItemStack item) {
        return getCount(new ItemHashEntry(item));
    }

    public void addCount(ItemStack item, int count) {
        addCount(new ItemHashEntry(item), count);
    }

    private void addCount(ItemHashEntry entry, int count) {
        map.merge(entry, count, Integer::sum);
    }

    public void decreaseCount(ItemStack item, int count) {
        decreaseCount(new ItemHashEntry(item), count);
    }

    private void decreaseCount(ItemHashEntry entry, int count) {
        if (map.containsKey(entry)) {
            int itemCount = map.get(entry) - count;
            if (itemCount <= 0) {
                map.remove(entry);
            } else {
                map.put(entry, itemCount);
            }
        }
    }

    public void remove(ItemHashEntry entry) {
        map.remove(entry);
    }

    public void put(ItemStack item, int count) {
        put(new ItemHashEntry(item), count);
    }

    public void put(ItemHashEntry wrap, int count) {
        map.put(wrap, count);
    }

    public void clear() {
        this.map.clear();
    }

    public Set<ItemHashEntry> keySet() {
        return map.keySet();
    }

    public boolean contains(ItemHashEntry entry) {
        return map.containsKey(entry);
    }

    public boolean contains(ItemStack item) {
        return contains(new ItemHashEntry(item));
    }

    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> items = NonNullList.create();
        for (Map.Entry<ItemHashEntry, Integer> entry : map.entrySet()) {
            int qty = entry.getValue();
            while (qty > 0) {
                ItemStack outStack = entry.getKey().getItemStack().copy();
                outStack.setCount(qty > outStack.getMaxStackSize() ? outStack.getMaxStackSize() : qty);
                qty -= outStack.getCount();
                items.add(outStack);
            }
        }
        return items;
    }

    public Map<ItemHashEntry, Integer> getItemCounts() {
        return map;
    }

    public void readFromNBT(CompoundTag tag) {
        ListTag entryList = tag.getList("entryList", Tag.TAG_COMPOUND);
        for (int i = 0; i < entryList.size(); i++) {
            putEntryFromNBT(entryList.getCompound(i));
        }
    }

    public void putEntryFromNBT(CompoundTag entryTag) {
        CompoundTag itemTag = entryTag.getCompound("item");
        ItemHashEntry entry = ItemHashEntry.readFromNBT(itemTag);
        if (!entry.getItemStack().isEmpty()) {
            int qty = entryTag.getInt("quantity");
            if (qty == 0) {
                map.remove(entry);
            } else {
                map.put(entry, qty);
            }
        }
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        ListTag entryList = new ListTag();
        for (ItemHashEntry entry : this.keySet()) {
            entryList.add(writeEntryToNBT(entry));
        }
        tag.put("entryList", entryList);
        return tag;
    }

    public CompoundTag writeEntryToNBT(ItemHashEntry entry) {
        CompoundTag entryTag = new CompoundTag();
        entryTag.put("item", entry.writeToNBT());
        entryTag.putInt("quantity", getCount(entry));
        return entryTag;
    }

    public int getTotalItemCount() {
        return map.values().stream().mapToInt(i -> i).sum();
    }
}
