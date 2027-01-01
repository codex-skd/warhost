package com.skd.warhost.automation.tile.worksite.fruitfarm;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class FruitCocoa implements IFruit {
    @Override
    public boolean matches(BlockState state) {
        return state.is(Blocks.COCOA);
    }

    @Override
    public boolean isRipe(BlockState state) {
        return matches(state) && state.getValue(BlockStateProperties.AGE_2) >= 2;
    }
}
