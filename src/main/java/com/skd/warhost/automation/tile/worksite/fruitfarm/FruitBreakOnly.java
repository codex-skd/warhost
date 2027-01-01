package com.skd.warhost.automation.tile.worksite.fruitfarm;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class FruitBreakOnly implements IFruit {
    @Override
    public boolean matches(BlockState state) {
        return state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN);
    }

    @Override
    public boolean isRipe(BlockState state) {
        return matches(state);
    }
}
