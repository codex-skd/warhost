package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

public class DefaultTreeScanner implements ITreeScanner {
    @Override
    public boolean matches(BlockState state) {
        return state.is(BlockTags.LOGS);
    }
}
