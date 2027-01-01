package com.skd.warhost.core.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Data-driven research recipe. The 1.12 system had one class per shape; 1.21 needs a single
 * recipe object with a shape flag because the recipe type selects the serializer.
 */
public class ResearchRecipe extends ResearchRecipeBase {
    private final boolean shapeless;

    public ResearchRecipe(String neededResearch, Recipe<?> delegate, ItemStack result) {
        super(neededResearch, delegate == null ? List.of() : delegate.getIngredients(), List.of(), 3, 3, result);
        this.shapeless = false;
    }

    public ResearchRecipe(String neededResearch, List<Ingredient> ingredients, List<Integer> counts,
                          int width, int height, boolean shapeless, ItemStack result) {
        super(neededResearch, ingredients, counts, width, height, result);
        this.shapeless = shapeless;
    }

    public boolean isShapeless() {
        return shapeless;
    }

    @Override
    public boolean matches(CraftingInput input) {
        return shapeless ? matchesShapeless(input) : matchesShaped(input);
    }

    private boolean matchesShaped(CraftingInput input) {
        int invWidth = input.width();
        int invHeight = input.height();
        int recipeWidth = getRecipeWidth();
        int recipeHeight = getRecipeHeight();
        if (recipeWidth <= 0 || recipeHeight <= 0) {
            return false;
        }
        List<IIngredientCount> ingredients = getIngredientCounts();
        for (int startX = 0; startX <= invWidth - recipeWidth; startX++) {
            for (int startY = 0; startY <= invHeight - recipeHeight; startY++) {
                if (checkMatch(input, ingredients, startX, startY)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkMatch(CraftingInput input, List<IIngredientCount> ingredients, int startX, int startY) {
        int invWidth = input.width();
        int invHeight = input.height();
        int recipeWidth = getRecipeWidth();
        int recipeHeight = getRecipeHeight();
        for (int x = 0; x < invWidth; x++) {
            for (int y = 0; y < invHeight; y++) {
                int subX = x - startX;
                int subY = y - startY;
                IIngredientCount target = null;
                if (subX >= 0 && subY >= 0 && subX < recipeWidth && subY < recipeHeight) {
                    int index = subX + subY * recipeWidth;
                    if (index >= 0 && index < ingredients.size()) {
                        target = ingredients.get(index);
                    }
                }
                ItemStack stack = input.getItem(x, y);
                if (target == null) {
                    if (!stack.isEmpty()) {
                        return false;
                    }
                } else if (!target.test(stack)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean matchesShapeless(CraftingInput input) {
        List<IIngredientCount> ingredients = new ArrayList<>(getIngredientCounts());
        List<Boolean> matched = new ArrayList<>();
        for (int i = 0; i < ingredients.size(); i++) {
            matched.add(false);
        }
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            boolean found = false;
            for (int i = 0; i < ingredients.size(); i++) {
                if (!matched.get(i) && ingredients.get(i).test(stack)) {
                    matched.set(i, true);
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return !matched.contains(false);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return shapeless ? ResearchRecipes.SHAPELESS_SERIALIZER.get() : ResearchRecipes.SHAPED_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return shapeless ? ResearchRecipes.SHAPELESS_TYPE.get() : ResearchRecipes.SHAPED_TYPE.get();
    }
}
