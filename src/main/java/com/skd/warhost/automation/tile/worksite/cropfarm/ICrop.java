package com.skd.warhost.automation.tile.worksite.cropfarm;

import net.minecraft.world.level.block.state.BlockState;

public interface ICrop {
    boolean matches(BlockState state);

    boolean isRipe(BlockState state);
}
