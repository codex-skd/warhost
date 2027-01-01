package com.skd.warhost.core.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.List;

public class ShapelessResearchRecipeSerializer implements RecipeSerializer<ResearchRecipe> {
    private static final MapCodec<ResearchRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("research", "").forGetter(ResearchRecipe::getResearch),
            ItemStack.CODEC.fieldOf("result").forGetter(ResearchRecipe::getRecipeOutput),
            Ingredient.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(r -> r.getIngredients()),
            Codec.INT.listOf().optionalFieldOf("counts", List.of()).forGetter(ResearchRecipe::getRequiredCounts)
    ).apply(instance, (research, result, ingredients, counts) ->
            new ResearchRecipe(research, ingredients, counts, 3, 3, true, result)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ResearchRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                buf.writeUtf(recipe.getResearch());
                ItemStack.STREAM_CODEC.encode(buf, recipe.getRecipeOutput());
                ResearchRecipeSerializer.writeIngredients(buf, recipe, true);
            },
            buf -> ResearchRecipeSerializer.readRecipe(buf, true)
    );

    public ShapelessResearchRecipeSerializer() {
    }

    @Override
    public MapCodec<ResearchRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ResearchRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
