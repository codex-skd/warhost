package com.skd.warhost.automation.tile.worksite.cropfarm;

import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CropDefault implements ICrop {
    @Override
    public boolean matches(BlockState state) {
        return state.getBlock() instanceof CropBlock;
    }

    @Override
    public boolean isRipe(BlockState state) {
        return matches(state) && ((CropBlock) state.getBlock()).isMaxAge(state);
    }
}
