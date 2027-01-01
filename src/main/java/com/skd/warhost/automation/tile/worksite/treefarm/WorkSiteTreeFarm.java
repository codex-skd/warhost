package com.skd.warhost.automation.tile.worksite.treefarm;

import com.skd.warhost.automation.worksite.treefarm.WorksiteTreeFarm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class WorkSiteTreeFarm extends WorksiteTreeFarm {
    public WorkSiteTreeFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
