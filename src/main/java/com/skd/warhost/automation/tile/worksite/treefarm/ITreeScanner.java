package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.world.level.block.state.BlockState;

public interface ITreeScanner {
    boolean matches(BlockState state);
}
