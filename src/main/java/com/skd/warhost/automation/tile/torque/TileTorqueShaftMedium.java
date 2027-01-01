package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileTorqueShaftMedium extends TileTorqueShaft {
    public TileTorqueShaftMedium(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileTorqueShaftMedium(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_MEDIUM_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.med_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return AWAutomationStatics.med_transfer_max;
    }
}
