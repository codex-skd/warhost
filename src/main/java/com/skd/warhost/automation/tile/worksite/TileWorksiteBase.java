package com.skd.warhost.automation.tile.worksite;

import com.skd.warhost.automation.worksite.WorksiteBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileWorksiteBase extends WorksiteBase {
    protected TileWorksiteBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
