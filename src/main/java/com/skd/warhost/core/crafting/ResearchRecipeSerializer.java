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

public class ResearchRecipeSerializer implements RecipeSerializer<ResearchRecipe> {
    private static final MapCodec<ResearchRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("research", "").forGetter(ResearchRecipe::getResearch),
            ItemStack.CODEC.fieldOf("result").forGetter(ResearchRecipe::getRecipeOutput),
            Ingredient.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(r -> r.getIngredients()),
            Codec.INT.listOf().optionalFieldOf("counts", List.of()).forGetter(ResearchRecipe::getRequiredCounts),
            Codec.INT.optionalFieldOf("width", 3).forGetter(ResearchRecipe::getRecipeWidth),
            Codec.INT.optionalFieldOf("height", 3).forGetter(ResearchRecipe::getRecipeHeight)
    ).apply(instance, (research, result, ingredients, counts, width, height) ->
            new ResearchRecipe(research, ingredients, counts, width, height, false, result)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ResearchRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                buf.writeUtf(recipe.getResearch());
                ItemStack.STREAM_CODEC.encode(buf, recipe.getRecipeOutput());
                writeIngredients(buf, recipe, false);
            },
            buf -> readRecipe(buf, false)
    );

    static void writeIngredients(RegistryFriendlyByteBuf buf, ResearchRecipe recipe, boolean shapeless) {
        buf.writeBoolean(shapeless);
        buf.writeVarInt(recipe.getIngredients().size());
        for (Ingredient ingredient : recipe.getIngredients()) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
        List<Integer> counts = recipe.getRequiredCounts();
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            buf.writeVarInt(i < counts.size() ? counts.get(i) : 1);
        }
        buf.writeVarInt(recipe.getRecipeWidth());
        buf.writeVarInt(recipe.getRecipeHeight());
    }

    static ResearchRecipe readRecipe(RegistryFriendlyByteBuf buf, boolean shapeless) {
        String research = buf.readUtf();
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        buf.readBoolean();
        int size = buf.readVarInt();
        List<Ingredient> ingredients = new java.util.ArrayList<>();
        for (int i = 0; i < size; i++) {
            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        List<Integer> counts = new java.util.ArrayList<>();
        for (int i = 0; i < size; i++) {
            counts.add(buf.readVarInt());
        }
        int width = buf.readVarInt();
        int height = buf.readVarInt();
        return new ResearchRecipe(research, ingredients, counts, width, height, shapeless, result);
    }

    public ResearchRecipeSerializer() {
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
