package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileDistributor extends TileTorqueSidedCell {
    protected TileDistributor(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected double transferPower() {
        int in = orientation.getOpposite().ordinal();
        double out = 0;
        for (Direction direction : Direction.values()) {
            if (direction.ordinal() != in) {
                out += transferPowerTo(direction);
            }
        }
        return out;
    }

    @Override
    protected void balanceStorage() {
        int in = orientation.getOpposite().ordinal();
        TorqueCell input = storage[in];
        double totalRequested = 0;
        for (int i = 0; i < storage.length; i++) {
            if (i != in && connections[i]) {
                totalRequested += storage[i].getMaxEnergy() - storage[i].getEnergy();
            }
        }
        if (totalRequested > 0 && input.getEnergy() > 0) {
            double transfer = Math.min(totalRequested, input.getEnergy());
            double percent = transfer / totalRequested;
            double transferred = 0;
            for (int i = 0; i < storage.length; i++) {
                if (i != in && connections[i]) {
                    TorqueCell out = storage[i];
                    double trans = (out.getMaxEnergy() - out.getEnergy()) * percent;
                    transferred += trans;
                    out.setEnergy(out.getEnergy() + trans);
                }
            }
            input.setEnergy(input.getEnergy() - transferred);
        }
    }

    @Override
    public boolean canInputTorque(Direction from) {
        return from == orientation.getOpposite();
    }

    @Override
    public boolean canOutputTorque(Direction from) {
        return from != orientation.getOpposite();
    }
}
