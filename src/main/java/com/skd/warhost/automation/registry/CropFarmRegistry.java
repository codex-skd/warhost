package com.skd.warhost.automation.registry;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;

/** 1.12 CropFarmRegistry; the data-driven crop parsers are simplified to vanilla crop rules. */
public final class CropFarmRegistry {
    private CropFarmRegistry() {
    }

    public static boolean isTillable(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.ROOTED_DIRT);
    }

    public static BlockState getTilledState(BlockState state) {
        return isTillable(state) ? Blocks.FARMLAND.defaultBlockState() : state;
    }

    public static boolean isSoil(BlockState state) {
        return state.is(Blocks.FARMLAND) || state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.SOUL_SAND);
    }

    public static boolean isPlantable(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                && blockItem.getBlock() instanceof net.minecraft.world.level.block.CropBlock;
    }
}
