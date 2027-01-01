package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import com.skd.warhost.core.util.Trig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileTorqueSidedCell: six independent side cells. */
public abstract class TileTorqueSidedCell extends TileTorqueBase {
    private static final String TORQUE_TAG = "torque";
    private static final String CONNECTION_TAG = "connection";
    private static final String CLIENT_ENERGY_TAG = "clientEnergy";

    protected final TorqueCell[] storage = new TorqueCell[DIRECTION_LENGTH];
    protected final boolean[] connections = new boolean[DIRECTION_LENGTH];
    protected final float[] rotation = new float[DIRECTION_LENGTH];
    protected final float[] lastRotationDiff = new float[DIRECTION_LENGTH];
    protected final float[] clientEnergyState = new float[DIRECTION_LENGTH];
    protected final int[] clientDestEnergyState = new int[DIRECTION_LENGTH];
    private boolean connectionsDirty = true;

    protected TileTorqueSidedCell(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        double max = getMaxTransfer();
        for (int i = 0; i < DIRECTION_LENGTH; i++) {
            storage[i] = new TorqueCell(max, max, getMaxEnergy(), getEfficiency());
            connections[i] = true;
        }
    }

    protected abstract double getEfficiency();

    protected abstract double getMaxTransfer();

    protected double getMaxEnergy() {
        return getMaxTransfer();
    }

    protected void balanceStorage() {
        double total = 0;
        int count = 0;
        for (int i = 0; i < storage.length; i++) {
            if (connections[i]) {
                total += storage[i].getEnergy();
                count++;
            }
        }
        if (count == 0) {
            return;
        }
        double average = total / count;
        for (int i = 0; i < storage.length; i++) {
            if (connections[i]) {
                storage[i].setEnergy(average);
            }
        }
    }

    protected double transferPower() {
        double out = 0;
        for (Direction direction : Direction.values()) {
            if (canOutputTorque(direction)) {
                out += transferPowerTo(direction);
            }
        }
        return out;
    }

    @Override
    protected void tickServer() {
        refreshConnections();
        torqueLoss = 0;
        for (TorqueCell cell : storage) {
            torqueLoss += applyPowerDrain(cell);
        }
        torqueOut = transferPower();
        balanceStorage();
        torqueIn = 0;
        for (TorqueCell cell : storage) {
            torqueIn += cell.getEnergy();
        }
    }

    @Override
    protected void serverNetworkSynch() {
        for (Direction direction : Direction.values()) {
            TorqueCell cell = storage[direction.ordinal()];
            int next = (int) (cell.getPercentFull() * 100.d);
            if (next != clientDestEnergyState[direction.ordinal()]) {
                clientDestEnergyState[direction.ordinal()] = next;
                clientStateChanged();
            }
        }
    }

    @Override
    protected void updateRotation() {
        for (int i = 0; i < DIRECTION_LENGTH; i++) {
            if (clientEnergyState[i] > 0) {
                lastRotationDiff[i] = -(AWAutomationStatics.low_rpt * clientEnergyState[i] * 0.01f) * Trig.TORADIANS;
                rotation[i] += lastRotationDiff[i];
                rotation[i] %= Trig.PI * 2;
            } else {
                lastRotationDiff[i] = 0;
            }
        }
    }

    @Override
    protected void clientNetworkUpdate() {
        for (int i = 0; i < DIRECTION_LENGTH; i++) {
            if (!Mth.equal(clientEnergyState[i], clientDestEnergyState[i])) {
                if (networkUpdateTicks > 0) {
                    clientEnergyState[i] += (clientDestEnergyState[i] - clientEnergyState[i]) / networkUpdateTicks;
                } else {
                    clientEnergyState[i] = clientDestEnergyState[i];
                }
            }
        }
        if (networkUpdateTicks > 0) {
            networkUpdateTicks--;
        }
    }

    @Override
    protected double getTotalTorque() {
        double total = 0;
        for (TorqueCell cell : storage) {
            total += cell.getEnergy();
        }
        return total;
    }

    @Override
    public double getMaxTorque(@Nullable Direction from) {
        return from == null ? getMaxEnergy() : storage[from.ordinal()].getMaxEnergy();
    }

    @Override
    public double getTorqueStored(@Nullable Direction from) {
        return from == null ? getTotalTorque() : storage[from.ordinal()].getEnergy();
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        if (from == null) {
            double added = 0;
            for (TorqueCell cell : storage) {
                added += cell.addEnergy(energy - added);
            }
            return added;
        }
        return storage[from.ordinal()].addEnergy(energy);
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        return storage[from.ordinal()].drainEnergy(energy);
    }

    @Override
    public double getMaxTorqueOutput(Direction from) {
        return canOutputTorque(from) ? storage[from.ordinal()].getMaxTickOutput() : 0;
    }

    @Override
    public double getMaxTorqueInput(@Nullable Direction from) {
        return from != null && canInputTorque(from) ? storage[from.ordinal()].getMaxTickInput() : 0;
    }

    @Override
    public boolean useOutputRotation(@Nullable Direction from) {
        return from != null && connections[from.ordinal()];
    }

    @Override
    public boolean canOutputTorque(Direction towards) {
        return connections[towards.ordinal()];
    }

    @Override
    public boolean canInputTorque(@Nullable Direction from) {
        return from != null && connections[from.ordinal()];
    }

    @Override
    public float getClientOutputRotation(Direction from, float delta) {
        return getRenderRotation(rotation[from.ordinal()], lastRotationDiff[from.ordinal()], delta);
    }

    @Override
    public void onNeighborTileChanged() {
        super.onNeighborTileChanged();
        connectionsDirty = true;
    }

    private void refreshConnections() {
        if (level == null || !connectionsDirty) {
            return;
        }
        connectionsDirty = false;
        boolean changed = false;
        for (Direction direction : Direction.values()) {
            BlockPos offset = worldPosition.relative(direction);
            if (!level.isLoaded(offset)) {
                connectionsDirty = true;
                continue;
            }
            boolean connection = level.getBlockEntity(offset) instanceof com.skd.warhost.core.interfaces.ITorque.ITorqueTile;
            if (connections[direction.ordinal()] != connection) {
                connections[direction.ordinal()] = connection;
                changed = true;
            }
        }
        if (changed) {
            invalidateTorqueCache();
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag energy = new CompoundTag();
        CompoundTag connection = new CompoundTag();
        for (Direction direction : Direction.values()) {
            energy.putDouble(direction.getName(), storage[direction.ordinal()].getEnergy());
            connection.putBoolean(direction.getName(), connections[direction.ordinal()]);
            tag.putInt(CLIENT_ENERGY_TAG + direction.getName(), clientDestEnergyState[direction.ordinal()]);
        }
        tag.put(TORQUE_TAG, energy);
        tag.put(CONNECTION_TAG, connection);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TORQUE_TAG)) {
            CompoundTag energy = tag.getCompound(TORQUE_TAG);
            for (Direction direction : Direction.values()) {
                storage[direction.ordinal()].setEnergy(energy.getDouble(direction.getName()));
            }
        }
        if (tag.contains(CONNECTION_TAG)) {
            CompoundTag connection = tag.getCompound(CONNECTION_TAG);
            for (Direction direction : Direction.values()) {
                if (connection.contains(direction.getName())) {
                    connections[direction.ordinal()] = connection.getBoolean(direction.getName());
                }
            }
        }
        for (Direction direction : Direction.values()) {
            String key = CLIENT_ENERGY_TAG + direction.getName();
            if (tag.contains(key)) {
                clientDestEnergyState[direction.ordinal()] = tag.getInt(key);
            }
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        for (Direction direction : Direction.values()) {
            tag.putInt(CLIENT_ENERGY_TAG + direction.getName(), clientDestEnergyState[direction.ordinal()]);
        }
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        for (Direction direction : Direction.values()) {
            String key = CLIENT_ENERGY_TAG + direction.getName();
            if (tag.contains(key)) {
                clientDestEnergyState[direction.ordinal()] = tag.getInt(key);
            }
        }
    }
}
