package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileFlywheelController: input/output cells coupled to a flywheel storage. */
public abstract class TileFlywheelController extends TileTorqueSingleCell {
    private static final String POWERED_TAG = "powered";
    private static final String INPUT_ENERGY_TAG = "torqueEnergyIn";

    private boolean powered;
    private final TorqueCell inputCell;

    protected TileFlywheelController(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        double max = getMaxTransfer();
        double efficiency = getEfficiency();
        inputCell = new TorqueCell(max, max, max, efficiency);
        torqueCell = new TorqueCell(max, max, max, efficiency);
    }

    @Override
    protected void tickServer() {
        torqueLoss = applyPowerDrain(torqueCell) + applyPowerDrain(inputCell);
        com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage storage = getControlledFlywheel();
        if (storage != null) {
            torqueLoss += storage.torqueLoss;
        }
        torqueOut = transferPowerTo(getPrimaryFacing());
        double in = inputCell.getEnergy();
        double out = torqueCell.getEnergy();
        double addOutput = Math.min(in, torqueCell.getMaxEnergy() - out);
        in -= addOutput;
        out += addOutput;
        if (storage != null) {
            double storeToTransfer = Math.min(storage.storedEnergy, torqueCell.getMaxEnergy() - out);
            storage.storedEnergy -= storeToTransfer;
            out += storeToTransfer;
            double addToStore = Math.min(in, storage.maxEnergyStored - storage.storedEnergy);
            in -= addToStore;
            storage.storedEnergy += addToStore;
        }
        torqueCell.setEnergy(out);
        inputCell.setEnergy(in);
        prevEnergy = torqueCell.getEnergy();
    }

    @Nullable
    private com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage getControlledFlywheel() {
        if (level == null) {
            return null;
        }
        BlockPos below = worldPosition.below();
        return level.getBlockEntity(below) instanceof com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage storage
                && storage.isControl ? storage : null;
    }

    @Override
    public double getMaxTorqueOutput(Direction from) {
        return powered ? 0 : super.getMaxTorqueOutput(from);
    }

    @Nullable
    private TorqueCell getCell(@Nullable Direction from) {
        if (from == orientation) {
            return torqueCell;
        }
        return from == orientation.getOpposite() ? inputCell : null;
    }

    @Override
    public double getMaxTorque(@Nullable Direction from) {
        TorqueCell cell = getCell(from);
        return cell == null ? 0 : cell.getMaxEnergy();
    }

    @Override
    public double getTorqueStored(@Nullable Direction from) {
        TorqueCell cell = getCell(from);
        return cell == null ? 0 : cell.getEnergy();
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        TorqueCell cell = getCell(from);
        return cell == null ? 0 : cell.addEnergy(energy);
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        TorqueCell cell = getCell(from);
        return cell == null ? 0 : cell.drainEnergy(energy);
    }

    @Override
    public double getMaxTorqueInput(@Nullable Direction from) {
        TorqueCell cell = getCell(from);
        return cell == null ? 0 : cell.getMaxTickInput();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide()) {
            boolean newPowered = level.hasNeighborSignal(worldPosition);
            if (newPowered != powered) {
                powered = newPowered;
                setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(POWERED_TAG, powered);
        tag.putDouble(INPUT_ENERGY_TAG, inputCell.getEnergy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(POWERED_TAG)) {
            powered = tag.getBoolean(POWERED_TAG);
        }
        if (tag.contains(INPUT_ENERGY_TAG)) {
            inputCell.setEnergy(tag.getDouble(INPUT_ENERGY_TAG));
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putBoolean(POWERED_TAG, powered);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        powered = tag.getBoolean(POWERED_TAG);
    }
}
