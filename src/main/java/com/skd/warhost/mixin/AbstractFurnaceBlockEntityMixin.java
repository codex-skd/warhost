package com.skd.warhost.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Furnace half of CountedSmeltingRecipe. Recipes that give one item, i.e. all vanilla ones, are unaffected. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @ModifyReturnValue(
            method = "canBurn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/core/NonNullList;I)Z",
            at = @At("RETURN"))
    private static boolean warhost$resultCountFits(boolean original, RegistryAccess registries,
            @Nullable RecipeHolder<?> recipe, NonNullList<ItemStack> items, int maxStackSize) {
        if (!original || recipe == null) {
            return original;
        }
        ItemStack result = recipe.value().getResultItem(registries);
        ItemStack output = items.get(2);
        return result.getCount() <= 1 || output.isEmpty()
                || output.getCount() + result.getCount() <= Math.min(maxStackSize, output.getMaxStackSize());
    }

    @ModifyArg(
            method = "burn(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/core/NonNullList;I)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;grow(I)V"))
    private static int warhost$growByResultCount(int original, @Local(argsOnly = true) RegistryAccess registries,
            @Local(argsOnly = true) RecipeHolder<?> recipe) {
        return Math.max(original, recipe.value().getResultItem(registries).getCount());
    }
}
