package com.skd.warhost.structure.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Free-form item NBT helpers backed by the vanilla CUSTOM_DATA component. */
public final class ItemData {
    private ItemData() {
    }

    public static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void setTag(ItemStack stack, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag.copy()));
        }
    }

    public static void putString(ItemStack stack, String key, String value) {
        CompoundTag tag = tag(stack);
        tag.putString(key, value);
        setTag(stack, tag);
    }

    public static void putInt(ItemStack stack, String key, int value) {
        CompoundTag tag = tag(stack);
        tag.putInt(key, value);
        setTag(stack, tag);
    }

    public static void putBoolean(ItemStack stack, String key, boolean value) {
        CompoundTag tag = tag(stack);
        tag.putBoolean(key, value);
        setTag(stack, tag);
    }

    public static void putByte(ItemStack stack, String key, byte value) {
        CompoundTag tag = tag(stack);
        tag.putByte(key, value);
        setTag(stack, tag);
    }
}
