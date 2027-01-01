package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileTorqueSingleCell: one cell, rotation sync state. */
public abstract class TileTorqueSingleCell extends TileTorqueBase {
    private static final String CLIENT_ENERGY_TAG = "clientEnergy";
    private static final String TORQUE_ENERGY_TAG = "torqueEnergy";

    protected TorqueCell torqueCell;
    protected double clientEnergyState;
    protected int clientDestEnergyState;
    protected double rotation;
    protected double lastRotationDiff;

    protected TileTorqueSingleCell(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        double max = getMaxTransfer();
        torqueCell = new TorqueCell(max, max, max, getEfficiency());
    }

    protected abstract double getEfficiency();

    protected abstract double getMaxTransfer();

    @Override
    protected void tickServer() {
        torqueIn = torqueCell.getEnergy() - prevEnergy;
        torqueLoss = applyPowerDrain(torqueCell);
        torqueOut = transferPowerTo(getPrimaryFacing());
        prevEnergy = torqueCell.getEnergy();
    }

    @Override
    protected void serverNetworkSynch() {
        int percent = (int) (torqueCell.getPercentFull() * 100.d);
        int percent2 = torqueCell.getMaxOutput() > 0 ? (int) ((torqueOut / torqueCell.getMaxOutput()) * 100.d) : 0;
        int next = Math.max(percent, percent2);
        if (next != clientDestEnergyState) {
            clientDestEnergyState = next;
            clientStateChanged();
        }
    }

    @Override
    protected void updateRotation() {
        if (clientEnergyState > 0) {
            lastRotationDiff = -(AWAutomationStatics.low_rpt * clientEnergyState * 0.01d) * com.skd.warhost.core.util.Trig.TORADIANS;
            rotation += lastRotationDiff;
            rotation %= com.skd.warhost.core.util.Trig.PI * 2;
        } else {
            lastRotationDiff = 0;
        }
    }

    @Override
    protected void clientNetworkUpdate() {
        if (!Mth.equal((float) clientEnergyState, clientDestEnergyState)) {
            if (networkUpdateTicks > 0) {
                clientEnergyState += (clientDestEnergyState - clientEnergyState) / networkUpdateTicks;
                networkUpdateTicks--;
            } else {
                clientEnergyState = clientDestEnergyState;
            }
        }
    }

    @Override
    protected double getTotalTorque() {
        return torqueCell.getEnergy();
    }

    @Override
    public double getMaxTorque(@Nullable Direction from) {
        return torqueCell.getMaxEnergy();
    }

    @Override
    public double getTorqueStored(@Nullable Direction from) {
        return torqueCell.getEnergy();
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        return torqueCell.addEnergy(energy);
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        return torqueCell.drainEnergy(energy);
    }

    @Override
    public double getMaxTorqueOutput(Direction from) {
        return canOutputTorque(from) ? torqueCell.getMaxTickOutput() : 0;
    }

    @Override
    public double getMaxTorqueInput(@Nullable Direction from) {
        return canInputTorque(from) ? torqueCell.getMaxTickInput() : 0;
    }

    @Override
    public boolean useOutputRotation(@Nullable Direction from) {
        return true;
    }

    @Override
    public boolean canOutputTorque(Direction towards) {
        return towards == orientation;
    }

    @Override
    public boolean canInputTorque(@Nullable Direction from) {
        return from == orientation.getOpposite();
    }

    @Override
    public float getClientOutputRotation(Direction from, float delta) {
        return from == orientation ? getRenderRotation(rotation, lastRotationDiff, delta) : 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble(TORQUE_ENERGY_TAG, torqueCell.getEnergy());
        tag.putInt(CLIENT_ENERGY_TAG, clientDestEnergyState);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TORQUE_ENERGY_TAG)) {
            torqueCell.setEnergy(tag.getDouble(TORQUE_ENERGY_TAG));
        }
        if (tag.contains(CLIENT_ENERGY_TAG)) {
            clientDestEnergyState = tag.getInt(CLIENT_ENERGY_TAG);
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putInt(CLIENT_ENERGY_TAG, clientDestEnergyState);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(CLIENT_ENERGY_TAG)) {
            clientDestEnergyState = tag.getInt(CLIENT_ENERGY_TAG);
        }
    }
}
