package com.skd.warhost.core.crafting.wrappers;

import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.crafting.RecipeResourceLocation;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.Optional;

public class RegularCraftingWrapper implements ICraftingRecipe {
    private final RecipeHolder<CraftingRecipe> recipe;
    private final RecipeResourceLocation registryName;

    public RegularCraftingWrapper(RecipeHolder<CraftingRecipe> recipe) {
        this.recipe = recipe;
        this.registryName = new RecipeResourceLocation(RecipeResourceLocation.RecipeType.REGULAR, recipe.id());
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return recipe.value().getIngredients();
    }

    @Override
    public boolean matches(CraftingInput inv) {
        return recipe.value().matches(inv, null);
    }

    @Override
    public ItemStack getCraftingResult(CraftingInput inv) {
        return recipe.value().assemble(inv, RegistryAccess.EMPTY);
    }

    @Override
    public ItemStack getRecipeOutput() {
        return recipe.value().getResultItem(RegistryAccess.EMPTY);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return recipe.value().getRemainingItems(inv);
    }

    @Override
    public RecipeResourceLocation getRegistryName() {
        return registryName;
    }

    @Override
    public Optional<String> getNeededResearch() {
        return Optional.empty();
    }

    @Override
    public int getRecipeWidth() {
        return recipe.value() instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
    }

    @Override
    public int getRecipeHeight() {
        return recipe.value() instanceof ShapedRecipe shaped ? shaped.getHeight() : 3;
    }
}
