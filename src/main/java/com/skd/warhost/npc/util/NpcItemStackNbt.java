package com.skd.warhost.npc.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class NpcItemStackNbt {
    private NpcItemStackNbt() {
    }

    public static CompoundTag write(ItemStack stack) {
        if (stack.isEmpty()) {
            return new CompoundTag();
        }
        Tag encoded = ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, stack.copy()).result().orElse(new CompoundTag());
        return encoded instanceof CompoundTag compoundTag ? compoundTag : new CompoundTag();
    }

    public static ItemStack read(CompoundTag tag) {
        if (tag.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(ItemStack.EMPTY);
    }

    public static CompoundTag getCustomData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static void setCustomData(ItemStack stack, CompoundTag tag) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    public static CompoundTag getSubTag(ItemStack stack, String key) {
        CompoundTag data = getCustomData(stack);
        return data.contains(key) ? data.getCompound(key) : new CompoundTag();
    }

    public static void putSubTag(ItemStack stack, String key, CompoundTag value) {
        CompoundTag data = getCustomData(stack);
        data.put(key, value);
        setCustomData(stack, data);
    }
}
