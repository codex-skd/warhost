package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileTorqueShaftLight extends TileTorqueShaft {
    public TileTorqueShaftLight(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileTorqueShaftLight(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_LIGHT_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.low_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return AWAutomationStatics.low_transfer_max;
    }
}
