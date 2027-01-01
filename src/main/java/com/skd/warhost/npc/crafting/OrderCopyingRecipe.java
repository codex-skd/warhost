package com.skd.warhost.npc.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** 1.12 OrderCopyingRecipe: two order slips produce two with the first slip's data. */
public class OrderCopyingRecipe implements CraftingRecipe {
    private final Item order;

    public OrderCopyingRecipe(Item order) {
        this.order = order;
    }

    public Item getOrderItem() {
        return order;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() != order) {
                return false;
            }
            if (first.isEmpty()) {
                first = stack;
            } else if (second.isEmpty()) {
                second = stack;
            } else {
                return false;
            }
        }
        return !first.isEmpty() && !second.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty() || stack.getItem() != order) {
                continue;
            }
            if (first.isEmpty()) {
                first = stack;
            } else if (second.isEmpty()) {
                second = stack;
            }
        }
        if (first.isEmpty() || second.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = second.copy();
        result.applyComponents(first.getComponents());
        result.setCount(2);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return new ItemStack(order);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AWNpcCrafting.SERIALIZER.get();
    }

    // The recipe type is the default minecraft:crafting: no crafting grid looks up a type of its own.
    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    public static final Codec<Item> ITEM_CODEC = BuiltInRegistries.ITEM.byNameCodec();

    public static class Serializer implements RecipeSerializer<OrderCopyingRecipe> {
        private static final MapCodec<OrderCopyingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ITEM_CODEC.fieldOf("order").forGetter(OrderCopyingRecipe::getOrderItem)
        ).apply(instance, OrderCopyingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, OrderCopyingRecipe> STREAM_CODEC = StreamCodec.of(
                (buffer, recipe) -> buffer.writeResourceLocation(BuiltInRegistries.ITEM.getKey(recipe.order)),
                buffer -> new OrderCopyingRecipe(BuiltInRegistries.ITEM.get(buffer.readResourceLocation())));

        @Override
        public MapCodec<OrderCopyingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, OrderCopyingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
