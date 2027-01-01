package com.skd.warhost.vehicle.inventory;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

public class UpgradeStackHandler extends ItemStackHandler {
    private final VehicleBase vehicle;

    public UpgradeStackHandler(VehicleBase vehicle, int size) {
        super(size);
        this.vehicle = vehicle;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return UpgradeRegistry.getUpgrade(stack).map(upgrade -> vehicle.vehicleType.isUpgradeValid(upgrade)).orElse(false);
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
