package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.tile.torque.multiblock.TileWindmillBlade;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TileWindmillController extends TileTorqueSingleCell {
    public TileWindmillController(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        double max = AWAutomationStatics.low_transfer_max;
        torqueCell = new TorqueCell(max, max, max, AWAutomationStatics.low_efficiency_factor);
    }

    public TileWindmillController(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WINDMILL_GENERATOR_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.low_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return AWAutomationStatics.low_transfer_max;
    }

    @Override
    protected void tickServer() {
        if (level != null) {
            BlockPos behind = worldPosition.relative(getPrimaryFacing().getOpposite());
            if (level.getBlockEntity(behind) instanceof TileWindmillBlade blade && blade.getEnergy() > 0) {
                double energy = blade.getEnergy();
                blade.setEnergy(0);
                torqueCell.setEnergy(torqueCell.getEnergy() + energy);
            }
        }
        super.tickServer();
    }

    @Override
    public boolean canInputTorque(@Nullable Direction from) {
        return false;
    }
}
