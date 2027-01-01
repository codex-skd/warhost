package com.skd.warhost.automation.tile.worksite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileWorksiteFarm extends TileWorksiteBounded {
    protected TileWorksiteFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
