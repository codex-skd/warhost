package com.skd.warhost.core.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class ShapedResearchRecipe extends ResearchRecipe {
    public ShapedResearchRecipe(String research, ItemStack output, List<Ingredient> input, int width, int height) {
        super(research, input, List.of(), width, height, false, output);
    }

    public ShapedResearchRecipe(String research, ItemStack output, List<Ingredient> input, List<Integer> counts, int width, int height) {
        super(research, input, counts, width, height, false, output);
    }
}
