package com.skd.warhost.npc.crafting;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import com.skd.warhost.core.crafting.compat.CountedSmeltingRecipe;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;
import com.skd.warhost.core.registry.compat.RecipeTypes;

/** 1.12 AWNpcCrafting: four order-copying recipes driven by data-pack JSON. */
public final class AWNpcCrafting {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, "warhost");
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, "warhost");

    public static final DeferredHolder<RecipeType<?>, RecipeType<OrderCopyingRecipe>> TYPE =
            TYPES.register("order_copying",
                    () -> RecipeTypes.simple(ResourceLocation.fromNamespaceAndPath("warhost", "order_copying")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<OrderCopyingRecipe>> SERIALIZER =
            SERIALIZERS.register("order_copying", OrderCopyingRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CountedSmeltingRecipe>> COUNTED_SMELTING =
            SERIALIZERS.register("smelting", CountedSmeltingRecipe.Serializer::new);

    private AWNpcCrafting() {
    }
}
