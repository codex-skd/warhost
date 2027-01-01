package com.skd.warhost.core.crafting;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Matches the item and only requires the ingredient's custom data keys to be present in the input;
 * extra keys on the input are allowed (the 1.12 relaxed NBT comparison).
 */
public class IngredientNBTRelaxed extends IngredientCount {
    private final ItemStack stack;

    public IngredientNBTRelaxed(ItemStack stack) {
        super(Ingredient.of(stack), Math.max(1, stack.getCount()));
        this.stack = stack;
    }

    public ItemStack getStack() {
        return stack;
    }

    @Override
    public boolean test(ItemStack input) {
        if (input.isEmpty() || !input.is(stack.getItem())) {
            return false;
        }
        return nbtTagsMatch(input);
    }

    private boolean nbtTagsMatch(ItemStack input) {
        CompoundTag required = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (required.isEmpty()) {
            return true;
        }
        CompoundTag actual = input.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        CompoundTag merged = actual.copy();
        merged.merge(required);
        return actual.equals(merged);
    }
}
