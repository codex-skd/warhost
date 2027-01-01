package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileHandCrankedGenerator: turns player work into torque. */
public class TileHandCrankedGenerator extends TileTorqueSingleCell {
    private static final String INPUT_ENERGY_TAG = "inputEnergy";

    private final TorqueCell inputCell;

    public TileHandCrankedGenerator(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        double efficiency = AWAutomationStatics.low_efficiency_factor;
        torqueCell = new TorqueCell(0, 32, 32, efficiency);
        inputCell = new TorqueCell(32, 0, 150, efficiency);
    }

    public TileHandCrankedGenerator(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.HAND_CRANKED_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.low_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return 32.d;
    }

    @Override
    protected void tickServer() {
        double transfer = Math.min(2.d, torqueCell.getMaxEnergy() - torqueCell.getEnergy());
        transfer = Math.min(transfer, inputCell.getEnergy());
        inputCell.setEnergy(inputCell.getEnergy() - transfer);
        torqueCell.setEnergy(torqueCell.getEnergy() + transfer);
        super.tickServer();
        torqueLoss += applyPowerDrain(inputCell);
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand == null ? InteractionHand.MAIN_HAND : hand);
        if (stack.isEmpty() && !level.isClientSide()) {
            inputCell.setEnergy(inputCell.getEnergy() + com.skd.warhost.core.Config.ENERGY_PER_WORK_UNIT.get()
                    * AWAutomationStatics.hand_cranked_generator_output);
            setChanged();
            return true;
        }
        return super.onBlockClicked(player, hand);
    }

    @Override
    public double getMaxTorque(@Nullable Direction from) {
        return inputCell.getMaxEnergy() + torqueCell.getMaxEnergy();
    }

    @Override
    public double getTorqueStored(@Nullable Direction from) {
        return inputCell.getEnergy() + torqueCell.getEnergy();
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        if (from == getPrimaryFacing()) {
            return 0;
        }
        return from == Direction.UP || from == null ? inputCell.addEnergy(energy) : 0;
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        return from == getPrimaryFacing() ? torqueCell.drainEnergy(energy) : 0;
    }

    @Override
    public double getMaxTorqueInput(@Nullable Direction from) {
        return 0;
    }

    @Override
    public boolean canInputTorque(Direction from) {
        return false;
    }

    @Override
    public boolean canOutputTorque(Direction from) {
        return from == getPrimaryFacing();
    }

    @Override
    protected double getTotalTorque() {
        return inputCell.getEnergy() + torqueCell.getEnergy();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble(INPUT_ENERGY_TAG, inputCell.getEnergy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(INPUT_ENERGY_TAG)) {
            inputCell.setEnergy(tag.getDouble(INPUT_ENERGY_TAG));
        }
    }
}
