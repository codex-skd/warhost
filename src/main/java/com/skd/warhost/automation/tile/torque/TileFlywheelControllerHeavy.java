package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileFlywheelControllerHeavy extends TileFlywheelController {
    public TileFlywheelControllerHeavy(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileFlywheelControllerHeavy(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_HEAVY_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.high_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return AWAutomationStatics.high_storage_energy_max;
    }
}
