package com.skd.warhost.core.block;

import com.skd.warhost.core.tile.IBlockBreakHandler;
import com.skd.warhost.core.util.WorldTools;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class BlockBase extends Block {
    protected BlockBase(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            WorldTools.getTile(level, pos, IBlockBreakHandler.class).ifPresent(handler -> handler.onBlockBroken(state));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
