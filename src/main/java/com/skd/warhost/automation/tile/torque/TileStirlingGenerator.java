package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileStirlingGenerator; fuel handling kept server-side. */
public class TileStirlingGenerator extends TileTorqueSingleCell {
    private static final String BURN_TICKS_TAG = "burnTicks";
    private static final String BURN_TICKS_BASE_TAG = "burnTicksBase";
    private static final String INVENTORY_TAG = "inventory";

    private int burnTime;
    private int burnTimeBase;

    public final ItemStackHandler fuelInventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getBurnTime(RecipeType.SMELTING) > 0;
        }
    };

    public TileStirlingGenerator(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        torqueCell = new TorqueCell(0, 4, 1600, AWAutomationStatics.med_efficiency_factor);
    }

    public TileStirlingGenerator(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.STIRLING_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.med_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return 4.d;
    }

    @Override
    protected void tickServer() {
        ItemStack fuel = fuelInventory.getStackInSlot(0);
        if (burnTime <= 0 && torqueCell.getEnergy() < torqueCell.getMaxEnergy()) {
            int ticks = fuel.getBurnTime(RecipeType.SMELTING);
            if (ticks > 0) {
                fuel.shrink(1);
                if (fuel.isEmpty()) {
                    fuelInventory.setStackInSlot(0, ItemStack.EMPTY);
                } else {
                    fuelInventory.setStackInSlot(0, fuel);
                }
                burnTime = ticks;
                burnTimeBase = ticks;
            }
        } else if (burnTime > 0) {
            torqueCell.setEnergy(torqueCell.getEnergy() + AWAutomationStatics.stirling_generator_output);
            burnTime--;
        }
        super.tickServer();
    }

    public int getBurnTime() {
        return burnTime;
    }

    public int getBurnTimeBase() {
        return burnTimeBase;
    }

    public ItemStack getFuel() {
        return fuelInventory.getStackInSlot(0);
    }

    public boolean insertFuel(ItemStack stack, boolean simulate) {
        if (stack.getBurnTime(RecipeType.SMELTING) <= 0) {
            return false;
        }
        ItemStack remaining = fuelInventory.insertItem(0, stack, simulate);
        return remaining.getCount() != stack.getCount();
    }

    @Override
    public boolean onBlockClicked(net.minecraft.world.entity.player.Player player, @Nullable net.minecraft.world.InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand == null ? net.minecraft.world.InteractionHand.MAIN_HAND : hand);
        if (!held.isEmpty() && held.getBurnTime(RecipeType.SMELTING) > 0) {
            if (!level.isClientSide() && insertFuel(held, false)) {
                return true;
            }
        }
        if (!level.isClientSide()) {
            AWAutomationMenus.openStirlingGenerator(player, worldPosition);
            return true;
        }
        return true;
    }

    @Override
    public boolean canInputTorque(@Nullable Direction from) {
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(BURN_TICKS_TAG, burnTime);
        tag.putInt(BURN_TICKS_BASE_TAG, burnTimeBase);
        tag.put(INVENTORY_TAG, fuelInventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(BURN_TICKS_TAG)) {
            burnTime = tag.getInt(BURN_TICKS_TAG);
        }
        if (tag.contains(BURN_TICKS_BASE_TAG)) {
            burnTimeBase = tag.getInt(BURN_TICKS_BASE_TAG);
        }
        if (tag.contains(INVENTORY_TAG)) {
            fuelInventory.deserializeNBT(registries, tag.getCompound(INVENTORY_TAG));
        }
    }
}
