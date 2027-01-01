package com.skd.warhost.automation.tile.worksite;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileWorksiteBounded extends WorksiteBounded {
    protected TileWorksiteBounded(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
