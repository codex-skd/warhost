package com.skd.warhost.vehicle.inventory;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

public class AmmoStackHandler extends ItemStackHandler {
    private final VehicleBase vehicle;

    public AmmoStackHandler(VehicleBase vehicle, int size) {
        super(size);
        this.vehicle = vehicle;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (!vehicle.level().isClientSide()) {
            vehicle.ammoHelper.updateAmmoCounts();
        }
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return AmmoRegistry.getAmmoForStack(stack)
                .map(ammo -> vehicle.vehicleType.isAmmoValidForInventory(ammo)).orElse(false);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
    }
}
