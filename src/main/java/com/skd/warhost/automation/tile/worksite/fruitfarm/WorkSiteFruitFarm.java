package com.skd.warhost.automation.tile.worksite.fruitfarm;

import com.skd.warhost.automation.worksite.fruitfarm.WorksiteFruitFarm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class WorkSiteFruitFarm extends WorksiteFruitFarm {
    public WorkSiteFruitFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
