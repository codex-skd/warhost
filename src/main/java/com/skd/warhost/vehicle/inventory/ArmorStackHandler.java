package com.skd.warhost.vehicle.inventory;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

public class ArmorStackHandler extends ItemStackHandler {
    private final VehicleBase vehicle;

    public ArmorStackHandler(VehicleBase vehicle, int size) {
        super(size);
        this.vehicle = vehicle;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return ArmorRegistry.getArmorForStack(stack).map(armor -> vehicle.vehicleType.isArmorValid(armor)).orElse(false);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (!vehicle.level().isClientSide()) {
            vehicle.upgradeHelper.updateUpgrades();
        }
    }
}
