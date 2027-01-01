package com.skd.warhost.automation.tile.worksite;

import com.skd.warhost.automation.worksite.WorksiteFishFarm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class WorkSiteFishFarm extends WorksiteFishFarm {
    public WorkSiteFishFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
