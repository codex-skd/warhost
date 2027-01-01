package com.skd.warhost.structure.util;

import com.skd.warhost.structure.block.WoodVariant;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Wood variant helpers (1.12 WoodVariantHelper), backed by CUSTOM_DATA. */
public final class WoodVariantHelper {
    private static final String VARIANT_TAG = "variant";

    private WoodVariantHelper() {
    }

    public static void setStackVariant(WoodVariant variant, ItemStack stack) {
        CompoundTag tag = new CompoundTag();
        tag.putString(VARIANT_TAG, variant.getName());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static WoodVariant getVariant(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(VARIANT_TAG) ? WoodVariant.byName(tag.getString(VARIANT_TAG)) : WoodVariant.OAK;
    }

    public static ItemStack getVariantStack(net.minecraft.world.item.Item item, WoodVariant variant) {
        ItemStack stack = new ItemStack(item);
        setStackVariant(variant, stack);
        return stack;
    }
}
