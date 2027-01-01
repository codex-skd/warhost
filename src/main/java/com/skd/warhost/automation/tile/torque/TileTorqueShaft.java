package com.skd.warhost.automation.tile.torque;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 TileTorqueShaft: single-cell shaft. Chain rendering details are renderer-side (A5b). */
public abstract class TileTorqueShaft extends TileTorqueSingleCell {
    protected TileTorqueShaft(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
