package com.skd.warhost.vehicle.inventory;

import com.skd.warhost.vehicle.armors.IVehicleArmor;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import com.skd.warhost.vehicle.registry.VehicleAmmoEntry;
import com.skd.warhost.vehicle.upgrades.IVehicleUpgradeType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

public class VehicleInventory {
    private static final String INVENTORY_TAG = "inventory";
    private final VehicleBase vehicle;

    public IItemHandler upgradeInventory;
    public IItemHandler ammoInventory;
    public IItemHandler armorInventory;
    public IItemHandler storageInventory;

    public VehicleInventory(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    public void setInventorySizes(int upgrade, int ammo, int armor, int storage) {
        this.ammoInventory = new AmmoStackHandler(vehicle, ammo);
        this.armorInventory = new ArmorStackHandler(vehicle, armor);
        this.storageInventory = new ItemStackHandler(storage);
        this.upgradeInventory = new UpgradeStackHandler(vehicle, upgrade);
    }

    public void writeToNBT(CompoundTag commonTag, HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (this.upgradeInventory instanceof ItemStackHandler handler) {
            tag.put("upgradeInventory", handler.serializeNBT(provider));
        }
        if (this.ammoInventory instanceof ItemStackHandler handler) {
            tag.put("ammoInventory", handler.serializeNBT(provider));
        }
        if (this.storageInventory instanceof ItemStackHandler handler) {
            tag.put("storageInventory", handler.serializeNBT(provider));
        }
        if (this.armorInventory instanceof ItemStackHandler handler) {
            tag.put("armorInventory", handler.serializeNBT(provider));
        }
        commonTag.put(INVENTORY_TAG, tag);
    }

    public void readFromNBT(CompoundTag commonTag, HolderLookup.Provider provider) {
        if (!commonTag.contains(INVENTORY_TAG)) {
            return;
        }
        CompoundTag tag = commonTag.getCompound(INVENTORY_TAG);
        if (this.upgradeInventory instanceof ItemStackHandler handler) {
            handler.deserializeNBT(provider, tag.getCompound("upgradeInventory"));
        }
        if (this.ammoInventory instanceof ItemStackHandler handler) {
            handler.deserializeNBT(provider, tag.getCompound("ammoInventory"));
        }
        if (this.storageInventory instanceof ItemStackHandler handler) {
            handler.deserializeNBT(provider, tag.getCompound("storageInventory"));
        }
        if (this.armorInventory instanceof ItemStackHandler handler) {
            handler.deserializeNBT(provider, tag.getCompound("armorInventory"));
        }
    }

    public List<IVehicleArmor> getInventoryArmor() {
        List<IVehicleArmor> armors = new ArrayList<>();
        if (this.armorInventory == null) {
            return armors;
        }
        for (int i = 0; i < this.armorInventory.getSlots(); i++) {
            ItemStack stack = this.armorInventory.getStackInSlot(i);
            ArmorRegistry.getArmorForStack(stack).ifPresent(armors::add);
        }
        return armors;
    }

    public List<IVehicleUpgradeType> getInventoryUpgrades() {
        List<IVehicleUpgradeType> upgrades = new ArrayList<>();
        if (this.upgradeInventory == null) {
            return upgrades;
        }
        for (int i = 0; i < this.upgradeInventory.getSlots(); i++) {
            ItemStack stack = this.upgradeInventory.getStackInSlot(i);
            UpgradeRegistry.getUpgrade(stack).ifPresent(upgrades::add);
        }
        return upgrades;
    }

    public List<VehicleAmmoEntry> getAmmoCounts() {
        List<VehicleAmmoEntry> counts = new ArrayList<>();
        if (this.ammoInventory == null) {
            return counts;
        }
        for (int i = 0; i < this.ammoInventory.getSlots(); i++) {
            ItemStack stack = this.ammoInventory.getStackInSlot(i);
            AmmoRegistry.getAmmoForStack(stack).ifPresent(ammo -> {
                boolean found = false;
                for (VehicleAmmoEntry ent : counts) {
                    if (ent.baseAmmoType == ammo) {
                        found = true;
                        ent.ammoCount += stack.getCount();
                        break;
                    }
                }
                if (!found) {
                    VehicleAmmoEntry entry = new VehicleAmmoEntry(ammo);
                    entry.ammoCount += stack.getCount();
                    counts.add(entry);
                }
            });
        }
        return counts;
    }
}
