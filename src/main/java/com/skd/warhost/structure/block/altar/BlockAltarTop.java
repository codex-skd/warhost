package com.skd.warhost.structure.block.altar;

import com.skd.warhost.structure.block.BlockBaseStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockAltarTop extends BlockBaseStructure {
    protected BlockAltarTop(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP);
    }

    @Override
    protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!fromPos.equals(pos.below())) {
            return;
        }
        if (!canSurvive(state, world, pos)) {
            dropResources(state, world, pos);
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
}
