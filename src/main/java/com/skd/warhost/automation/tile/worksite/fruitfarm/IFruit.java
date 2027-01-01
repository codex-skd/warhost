package com.skd.warhost.automation.tile.worksite.fruitfarm;

import net.minecraft.world.level.block.state.BlockState;

public interface IFruit {
    boolean matches(BlockState state);

    boolean isRipe(BlockState state);
}
