package com.skd.warhost.core.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Optional;

/**
 * 1.12 ICraftingRecipe adapted to the 1.21 crafting input. Research and regular recipes share this
 * view so the engineering station can treat both uniformly.
 */
public interface ICraftingRecipe {
    boolean isValid();

    NonNullList<Ingredient> getIngredients();

    default List<IIngredientCount> getIngredientCounts() {
        NonNullList<Ingredient> ingredients = getIngredients();
        NonNullList<IIngredientCount> ret = NonNullList.create();
        for (Ingredient ingredient : ingredients) {
            ret.add(new IngredientCount(ingredient, 1));
        }
        return ret;
    }

    boolean matches(CraftingInput inv);

    ItemStack getCraftingResult(CraftingInput inv);

    ItemStack getRecipeOutput();

    NonNullList<ItemStack> getRemainingItems(CraftingInput inv);

    RecipeResourceLocation getRegistryName();

    Optional<String> getNeededResearch();

    int getRecipeWidth();

    int getRecipeHeight();
}
