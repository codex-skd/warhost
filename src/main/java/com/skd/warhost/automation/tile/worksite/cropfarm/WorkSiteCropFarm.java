package com.skd.warhost.automation.tile.worksite.cropfarm;

import com.skd.warhost.automation.worksite.farm.WorksiteFarm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class WorkSiteCropFarm extends WorksiteFarm {
    public WorkSiteCropFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
