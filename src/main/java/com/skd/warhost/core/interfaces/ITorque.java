package com.skd.warhost.core.interfaces;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public final class ITorque {
    private ITorque() {
    }

    public interface ITorqueTile {
        double getMaxTorque(@Nullable Direction from);

        double getTorqueStored(@Nullable Direction from);

        double addTorque(@Nullable Direction from, double energy);

        double drainTorque(Direction from, double energy);

        double getMaxTorqueOutput(Direction from);

        double getMaxTorqueInput(@Nullable Direction from);

        boolean canOutputTorque(Direction from);

        boolean canInputTorque(Direction from);

        boolean useOutputRotation(@Nullable Direction from);

        float getClientOutputRotation(Direction from, float delta);
    }

    public static class TorqueCell {
        double maxInput;
        double maxOutput;
        double maxEnergy;
        double efficiency;
        protected double energy;

        public TorqueCell(double in, double out, double max, double eff) {
            maxInput = in;
            maxOutput = out;
            maxEnergy = max;
            efficiency = eff;
        }

        public double getEfficiency() {
            return efficiency;
        }

        public double getEnergy() {
            return energy;
        }

        public double getMaxEnergy() {
            return maxEnergy;
        }

        public void setEnergy(double in) {
            energy = Math.max(0, Math.min(in, maxEnergy));
        }

        public double addEnergy(double in) {
            if (Double.isNaN(in)) {
                throw new RuntimeException("Requested input may not be NAN");
            }
            in = Math.min(getMaxTickInput(), in);
            energy += in;
            return in;
        }

        public double drainEnergy(double request) {
            if (Double.isNaN(request)) {
                throw new RuntimeException("Requested drain may not be NAN");
            }
            request = Math.min(getMaxTickOutput(), request);
            energy -= request;
            return request;
        }

        public double getMaxInput() {
            return maxInput;
        }

        public double getMaxOutput() {
            return maxOutput;
        }

        public double getMaxTickInput() {
            return Math.min(maxInput, getMaxEnergy() - getEnergy());
        }

        public double getMaxTickOutput() {
            return Math.min(maxOutput, getEnergy());
        }

        public CompoundTag writeToNBT(CompoundTag tag) {
            tag.putDouble("energy", energy);
            return tag;
        }

        public void readFromNBT(CompoundTag tag) {
            energy = tag.getDouble("energy");
        }

        public double getPercentFull() {
            return maxEnergy > 0.d ? energy / maxEnergy : 0.d;
        }
    }

    public static class SidedTorqueCell extends TorqueCell {
        final Direction dir;
        final ITorqueTile owner;

        public SidedTorqueCell(double in, double out, double max, double eff, Direction dir, ITorqueTile owner) {
            super(in, out, max, eff);
            this.dir = dir;
            this.owner = owner;
        }

        @Override
        public double getMaxTickInput() {
            return owner.canInputTorque(dir) ? super.getMaxTickInput() : 0;
        }

        @Override
        public double getMaxTickOutput() {
            return owner.canOutputTorque(dir) ? super.getMaxTickOutput() : 0;
        }

        @Override
        public double addEnergy(double in) {
            return owner.canInputTorque(dir) ? super.addEnergy(in) : 0;
        }

        @Override
        public double drainEnergy(double request) {
            return owner.canOutputTorque(dir) ? super.drainEnergy(request) : 0;
        }
    }
}
