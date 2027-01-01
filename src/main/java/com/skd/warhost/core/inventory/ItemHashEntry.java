package com.skd.warhost.core.inventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ItemHashEntry {
    private final CompoundTag itemTag;
    private ItemStack cacheStack = ItemStack.EMPTY;
    private String cachedNameAndTooltip = "";

    public ItemHashEntry(ItemStack item) {
        ItemStack copy = item.copy();
        copy.setCount(1);
        Tag encoded = ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, copy).result().orElse(new CompoundTag());
        itemTag = encoded instanceof CompoundTag compoundTag ? compoundTag : new CompoundTag();
    }

    @Override
    public int hashCode() {
        return itemTag.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        return obj instanceof ItemHashEntry entry && itemTag.equals(entry.itemTag);
    }

    public ItemStack getItemStack() {
        if (cacheStack.isEmpty()) {
            cacheStack = ItemStack.CODEC.parse(NbtOps.INSTANCE, itemTag).result().orElse(ItemStack.EMPTY);
        }
        return cacheStack;
    }

    public String getNameAndTooltip() {
        if (cachedNameAndTooltip.isEmpty()) {
            cachedNameAndTooltip = getItemStack().getHoverName().getString().toLowerCase();
        }
        return cachedNameAndTooltip;
    }

    public CompoundTag writeToNBT() {
        return itemTag.copy();
    }

    public static ItemHashEntry readFromNBT(CompoundTag tag) {
        ItemStack stack = ItemStack.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(ItemStack.EMPTY);
        return new ItemHashEntry(stack);
    }
}
