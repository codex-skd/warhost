package com.skd.warhost.core.crafting;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;
import com.skd.warhost.core.registry.compat.RecipeTypes;

public final class ResearchRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, "warhost");
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "warhost");

    public static final DeferredHolder<RecipeType<?>, RecipeType<ResearchRecipe>> SHAPED_TYPE = TYPES.register("shaped_research",
            () -> RecipeTypes.simple(ResourceLocation.fromNamespaceAndPath("warhost", "shaped_research")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<ResearchRecipe>> SHAPELESS_TYPE = TYPES.register("shapeless_research",
            () -> RecipeTypes.simple(ResourceLocation.fromNamespaceAndPath("warhost", "shapeless_research")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ResearchRecipe>> SHAPED_SERIALIZER = SERIALIZERS.register("shaped_research",
            ResearchRecipeSerializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ResearchRecipe>> SHAPELESS_SERIALIZER = SERIALIZERS.register("shapeless_research",
            ShapelessResearchRecipeSerializer::new);

    private ResearchRecipes() {
    }
}
