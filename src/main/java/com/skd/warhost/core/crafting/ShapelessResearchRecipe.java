package com.skd.warhost.core.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class ShapelessResearchRecipe extends ResearchRecipe {
    public ShapelessResearchRecipe(String research, List<Ingredient> ingredients, List<Integer> counts, ItemStack result) {
        super(research, ingredients, counts, 3, 3, true, result);
    }

    public ShapelessResearchRecipe(String research, List<Ingredient> ingredients, ItemStack result) {
        this(research, ingredients, List.of(), result);
    }
}
