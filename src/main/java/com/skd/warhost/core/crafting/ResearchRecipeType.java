package com.skd.warhost.core.crafting;

import net.minecraft.world.item.crafting.RecipeType;

/**
 * Recipe type facade. The actual registry objects live in {@link ResearchRecipes} so they can be
 * registered through a DeferredRegister (1.21 resolves recipe types through the registry).
 */
public final class ResearchRecipeType {
    public static RecipeType<ResearchRecipe> shaped() {
        return ResearchRecipes.SHAPED_TYPE.get();
    }

    public static RecipeType<ResearchRecipe> shapeless() {
        return ResearchRecipes.SHAPELESS_TYPE.get();
    }

    private ResearchRecipeType() {
    }
}
