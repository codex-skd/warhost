package com.skd.warhost.core.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 1.12 metadata-based subtypes are represented through CUSTOM_DATA on 1.21 stacks.
 */
public class ItemMulti extends ItemBase {
    public static final String SUBTYPE_TAG = "subtype";

    private final HashMap<Integer, String> subItems = new HashMap<>();

    public ItemMulti(Properties properties) {
        super(properties);
    }

    public ItemMulti(String modID, String regName) {
        this(new Properties());
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "." + getSubType(stack);
    }

    public void addSubItem(int num, String modelName) {
        subItems.putIfAbsent(num, modelName);
    }

    public void addSubItem(int num, String modelName, String ore) {
        // Ore dictionary is gone in 1.21; item tags are registered by the owning module.
        addSubItem(num, modelName);
    }

    public ItemStack getSubItem(int num) {
        ItemStack stack = new ItemStack(this);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(SUBTYPE_TAG, num));
        return stack;
    }

    public Set<Integer> getSubTypes() {
        return subItems.keySet();
    }

    public Map<Integer, String> getSubItems() {
        return subItems;
    }

    public static int getSubType(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getInt(SUBTYPE_TAG);
    }
}
