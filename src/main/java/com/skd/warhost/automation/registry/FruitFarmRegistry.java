package com.skd.warhost.automation.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** 1.12 FruitFarmRegistry; data-driven fruit types are reduced to cocoa/melon/pumpkin rules. */
public final class FruitFarmRegistry {
    private FruitFarmRegistry() {
    }

    public static boolean isPlantable(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof CocoaBlock;
    }

    public static boolean isRipe(BlockState state) {
        if (state.hasProperty(BlockStateProperties.AGE_2)) {
            return state.getValue(BlockStateProperties.AGE_2) >= 2;
        }
        return state.is(net.minecraft.world.level.block.Blocks.MELON) || state.is(net.minecraft.world.level.block.Blocks.PUMPKIN);
    }
}
