package com.skd.warhost.automation.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 TreeFarmRegistry; data-driven scanners are reduced to the vanilla sapling/soil rules. */
public final class TreeFarmRegistry {
    private TreeFarmRegistry() {
    }

    public static boolean isPlantable(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof SaplingBlock;
    }

    public static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND);
    }

    public static boolean isTrunk(BlockState state) {
        return state.is(BlockTags.LOGS);
    }

    public static boolean isLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES);
    }
}
