package com.skd.warhost.core.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 1.21 replacement for the 1.12 Ingredient subclass that carried a required stack count.
 * Vanilla Ingredient is final, so the count is kept next to the ingredient instead.
 */
public interface IIngredientCount {
    int getCount();

    Ingredient getIngredient();

    boolean test(ItemStack stack);

    default ItemStack[] getMatchingStacks() {
        return getIngredient().getItems();
    }
}
