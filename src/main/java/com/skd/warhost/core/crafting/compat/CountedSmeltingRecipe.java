package com.skd.warhost.core.crafting.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.warhost.npc.crafting.AWNpcCrafting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmeltingRecipe;

/**
 * Furnace recipe whose result keeps its count. NeoForge patches the vanilla serializer and furnace for this;
 * vanilla (and Fabric) read every cooking result as a single item. AbstractFurnaceBlockEntityMixin does the
 * furnace half. The recipe type is still minecraft:smelting.
 */
public class CountedSmeltingRecipe extends SmeltingRecipe {
    public CountedSmeltingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result,
            float experience, int cookingTime) {
        super(group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AWNpcCrafting.COUNTED_SMELTING.get();
    }

    public static class Serializer implements RecipeSerializer<CountedSmeltingRecipe> {
        private static final MapCodec<CountedSmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
                CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC)
                        .forGetter(recipe -> recipe.category),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
                ItemStack.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(recipe -> recipe.experience),
                Codec.INT.fieldOf("cookingtime").orElse(200).forGetter(recipe -> recipe.cookingTime)
        ).apply(instance, CountedSmeltingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CountedSmeltingRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, recipe -> recipe.group,
                        ByteBufCodecs.fromCodec(CookingBookCategory.CODEC), recipe -> recipe.category,
                        Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.ingredient,
                        ItemStack.STREAM_CODEC, recipe -> recipe.result,
                        ByteBufCodecs.FLOAT, recipe -> recipe.experience,
                        ByteBufCodecs.VAR_INT, recipe -> recipe.cookingTime,
                        CountedSmeltingRecipe::new);

        @Override
        public MapCodec<CountedSmeltingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CountedSmeltingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
