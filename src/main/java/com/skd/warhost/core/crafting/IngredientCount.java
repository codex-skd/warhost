package com.skd.warhost.core.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;

public class IngredientCount implements IIngredientCount {
    private final Ingredient ingredient;
    private final int count;

    public IngredientCount(ItemStack stack) {
        this(Ingredient.of(stack), stack.getCount());
    }

    public IngredientCount(Ingredient ingredient, int count) {
        this.ingredient = ingredient;
        this.count = Math.max(1, count);
    }

    @Override
    public int getCount() {
        return count;
    }

    @Override
    public Ingredient getIngredient() {
        return ingredient;
    }

    @Override
    public boolean test(ItemStack stack) {
        if (ingredient.isEmpty()) {
            return stack.isEmpty();
        }
        return !stack.isEmpty() && stack.getCount() >= count && ingredient.test(stack);
    }

    public ItemStack[] getMatchingStacks() {
        List<ItemStack> matchingStacks = new ArrayList<>();
        for (ItemStack stack : ingredient.getItems()) {
            matchingStacks.add(stack.copyWithCount(count));
        }
        return matchingStacks.toArray(new ItemStack[0]);
    }
}
