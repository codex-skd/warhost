package com.skd.warhost.core.crafting.wrappers;

import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.crafting.RecipeResourceLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public class NoRecipeWrapper implements ICraftingRecipe {
    public static final NoRecipeWrapper INSTANCE = new NoRecipeWrapper();

    private NoRecipeWrapper() {
    }

    @Override
    public boolean isValid() {
        return false;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    @Override
    public boolean matches(CraftingInput inv) {
        return false;
    }

    @Override
    public ItemStack getCraftingResult(CraftingInput inv) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return NonNullList.create();
    }

    @Override
    public RecipeResourceLocation getRegistryName() {
        return RecipeResourceLocation.NO_RECIPE_REGISTRY_NAME;
    }

    @Override
    public Optional<String> getNeededResearch() {
        return Optional.empty();
    }

    @Override
    public int getRecipeWidth() {
        return 0;
    }

    @Override
    public int getRecipeHeight() {
        return 0;
    }
}
