package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ChorusFlowerDrop implements IBlockExtraDrop {
    @Override
    public boolean matches(BlockState state) {
        return state.is(Blocks.CHORUS_FLOWER);
    }
}
