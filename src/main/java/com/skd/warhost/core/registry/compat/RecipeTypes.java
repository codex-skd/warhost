package com.skd.warhost.core.registry.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public final class RecipeTypes {
    private RecipeTypes() {
    }

    public static <T extends Recipe<?>> RecipeType<T> simple(ResourceLocation id) {
        return new RecipeType<T>() {
            @Override
            public String toString() {
                return id.toString();
            }
        };
    }
}
