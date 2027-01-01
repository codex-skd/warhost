package com.skd.warhost.core.block;

import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class BlockBaseCore extends BlockBase implements BlockRotationHandler.IRotatableBlock {
    protected BlockBaseCore(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockRotationHandler.RotationType getRotationType() {
        return BlockRotationHandler.RotationType.FOUR_WAY;
    }

    @Override
    public boolean invertFacing() {
        return true;
    }
}
