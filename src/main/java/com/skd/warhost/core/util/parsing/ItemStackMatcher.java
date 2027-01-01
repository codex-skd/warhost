package com.skd.warhost.core.util.parsing;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class ItemStackMatcher implements Predicate<ItemStack> {
    public static final String META_TAG = "meta";

    private final Item item;
    private final Predicate<Integer> metaMatches;
    @Nullable
    private final CompoundTag tagCompound;
    private final boolean ignoreNbt;

    private ItemStackMatcher(Item item, Predicate<Integer> metaMatches, @Nullable CompoundTag tagCompound, boolean ignoreNbt) {
        this.item = item;
        this.metaMatches = metaMatches;
        this.tagCompound = tagCompound;
        this.ignoreNbt = ignoreNbt;
    }

    @Override
    public boolean test(ItemStack input) {
        if (input.getItem() != item) {
            return false;
        }
        CompoundTag data = input.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!metaMatches.test(data.getInt(META_TAG))) {
            return false;
        }
        if (ignoreNbt) {
            return true;
        }
        if (tagCompound == null) {
            return data.isEmpty();
        }
        return net.minecraft.nbt.NbtUtils.compareNbt(tagCompound, data, true);
    }

    public static class Builder {
        private final Item item;
        private int meta = -1;
        private CompoundTag tagCompound = null;
        private boolean ignoreNbt = false;

        public Builder(Item item) {
            this.item = item;
        }

        public Builder setMeta(int meta) {
            this.meta = meta;
            return this;
        }

        public Builder setTagCompound(@Nullable CompoundTag tagCompound) {
            this.tagCompound = tagCompound;
            return this;
        }

        Builder setIgnoreNbt(boolean ignoreNbt) {
            this.ignoreNbt = ignoreNbt;
            return this;
        }

        public ItemStackMatcher build() {
            return new ItemStackMatcher(item, meta == -1 ? i -> true : i -> i == meta, tagCompound, ignoreNbt);
        }
    }
}
