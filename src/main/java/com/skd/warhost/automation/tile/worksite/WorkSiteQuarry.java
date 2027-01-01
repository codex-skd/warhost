package com.skd.warhost.automation.tile.worksite;

import com.skd.warhost.automation.worksite.quarry.WorksiteQuarry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 class name alias. */
public class WorkSiteQuarry extends WorksiteQuarry {
    public WorkSiteQuarry(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
