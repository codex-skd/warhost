package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.List;

public interface IBlockExtraDrop {
    boolean matches(BlockState state);

    default List<ItemStack> getDrops(BlockGetter world, BlockPos pos, BlockState state, int fortune) {
        return Collections.emptyList();
    }
}
