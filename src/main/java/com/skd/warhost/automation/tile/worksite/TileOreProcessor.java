package com.skd.warhost.automation.tile.worksite;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 TileOreProcessor; processing recipes are GUI/config driven (A5b). */
public class TileOreProcessor extends WorksiteBounded {
    public TileOreProcessor(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.CRAFTING;
    }
}
