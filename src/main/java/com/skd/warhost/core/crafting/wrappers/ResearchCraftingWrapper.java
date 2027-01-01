package com.skd.warhost.core.crafting.wrappers;

import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.crafting.ResearchRecipeBase;
import com.skd.warhost.core.crafting.RecipeResourceLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public class ResearchCraftingWrapper implements ICraftingRecipe {
    private static final NonNullList<ItemStack> EMPTY_STACK_LIST = NonNullList.withSize(9, ItemStack.EMPTY);
    private final ResearchRecipeBase recipe;
    private final RecipeResourceLocation registryName;

    public ResearchCraftingWrapper(ResearchRecipeBase recipe) {
        this.recipe = recipe;
        this.registryName = new RecipeResourceLocation(RecipeResourceLocation.RecipeType.RESEARCH, recipe.getRegistryName().getResourceLocation());
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return recipe.getIngredients();
    }

    @Override
    public java.util.List<com.skd.warhost.core.crafting.IIngredientCount> getIngredientCounts() {
        return recipe.getIngredientCounts();
    }

    @Override
    public boolean matches(CraftingInput inv) {
        return recipe.matches(inv);
    }

    @Override
    public ItemStack getCraftingResult(CraftingInput inv) {
        return recipe.getCraftingResult(inv);
    }

    @Override
    public ItemStack getRecipeOutput() {
        return recipe.getRecipeOutput();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return EMPTY_STACK_LIST;
    }

    @Override
    public RecipeResourceLocation getRegistryName() {
        return registryName;
    }

    @Override
    public Optional<String> getNeededResearch() {
        return Optional.of(recipe.getResearch());
    }

    @Override
    public int getRecipeWidth() {
        return recipe.getRecipeWidth();
    }

    @Override
    public int getRecipeHeight() {
        return recipe.getRecipeHeight();
    }
}
