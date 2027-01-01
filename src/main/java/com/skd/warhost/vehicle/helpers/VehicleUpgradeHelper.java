package com.skd.warhost.vehicle.helpers;

import com.skd.warhost.vehicle.armors.IVehicleArmor;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.missiles.DamageType;
import com.skd.warhost.vehicle.network.PacketUpgradeUpdate;
import com.skd.warhost.vehicle.network.PacketVehicleBase;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import com.skd.warhost.vehicle.upgrades.IVehicleUpgradeType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.List;

public class VehicleUpgradeHelper implements INBTSerializable<CompoundTag> {
    private List<IVehicleUpgradeType> upgrades = new ArrayList<>();
    private List<IVehicleArmor> installedArmor = new ArrayList<>();
    private final List<IVehicleUpgradeType> validUpgrades = new ArrayList<>();
    private final List<IVehicleArmor> validArmorTypes = new ArrayList<>();
    private final VehicleBase vehicle;

    public VehicleUpgradeHelper(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    public void updateUpgrades() {
        if (vehicle.level().isClientSide()) {
            return;
        }
        upgrades = vehicle.inventory.getInventoryUpgrades();
        CompoundTag tag = new CompoundTag();
        serializeUpgrades(tag);
        installedArmor = vehicle.inventory.getInventoryArmor();
        serializeInstalledArmors(tag);

        PacketVehicleBase pkt = new PacketUpgradeUpdate(vehicle);
        com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle, pkt);
        this.updateUpgradeStats();
    }

    private void serializeUpgrades(CompoundTag tag) {
        ListTag upgradesNbt = new ListTag();
        for (String upgrade : serializeUpgrades()) {
            upgradesNbt.add(StringTag.valueOf(upgrade));
        }
        tag.put("upgrades", upgradesNbt);
    }

    public String[] serializeUpgrades() {
        String[] registryNames = new String[this.upgrades.size()];
        for (int i = 0; i < this.upgrades.size(); i++) {
            registryNames[i] = this.upgrades.get(i).getRegistryName().toString();
        }
        return registryNames;
    }

    private void serializeInstalledArmors(CompoundTag tag) {
        ListTag armorTypes = new ListTag();
        for (String armor : serializeInstalledArmors()) {
            armorTypes.add(StringTag.valueOf(armor));
        }
        tag.put("armors", armorTypes);
    }

    public String[] serializeInstalledArmors() {
        String[] armors = new String[installedArmor.size()];
        for (int i = 0; i < installedArmor.size(); i++) {
            armors[i] = installedArmor.get(i).getRegistryName().toString();
        }
        return armors;
    }

    public void updateUpgrades(String[] armorRegistryNames, String[] upgradeRegistryNames) {
        deserializeInstalledArmor(armorRegistryNames);
        deserializeUpgrades(upgradeRegistryNames);
        updateUpgradeStats();
    }

    public List<IVehicleUpgradeType> getUpgrades() {
        return upgrades;
    }

    private void deserializeInstalledArmor(CompoundTag tag) {
        ListTag armorTypes = tag.getList("armors", Tag.TAG_STRING);
        String[] armorRegistryNames = new String[armorTypes.size()];
        for (int i = 0; i < armorRegistryNames.length; i++) {
            armorRegistryNames[i] = armorTypes.getString(i);
        }
        deserializeInstalledArmor(armorRegistryNames);
    }

    private void deserializeInstalledArmor(String[] armorRegistryNames) {
        installedArmor.clear();
        for (String armorRegistryName : armorRegistryNames) {
            ArmorRegistry.getArmorType(ResourceLocation.parse(armorRegistryName)).ifPresent(armor -> installedArmor.add(armor));
        }
    }

    private void deserializeUpgrades(CompoundTag tag) {
        ListTag upgradeTypes = tag.getList("upgrades", Tag.TAG_STRING);
        String[] upgradeRegistryNames = new String[upgradeTypes.size()];
        for (int i = 0; i < upgradeRegistryNames.length; i++) {
            upgradeRegistryNames[i] = upgradeTypes.getString(i);
        }
        deserializeUpgrades(upgradeRegistryNames);
    }

    private void deserializeUpgrades(String[] upgradeRegistryNames) {
        upgrades.clear();
        for (String upgradeRegistryName : upgradeRegistryNames) {
            UpgradeRegistry.getUpgrade(ResourceLocation.parse(upgradeRegistryName)).ifPresent(upgrades::add);
        }
    }

    public void updateUpgradeStats() {
        vehicle.resetCurrentStats();
        for (IVehicleUpgradeType upgrade : this.upgrades) {
            upgrade.applyVehicleEffects(vehicle);
        }
        for (IVehicleArmor armor : this.installedArmor) {
            vehicle.currentExplosionResist += armor.getExplosiveDamageReduction();
            vehicle.currentFireResist += armor.getFireDamageReduction();
            vehicle.currentGenericResist += armor.getGeneralDamageReduction();
            vehicle.currentWeight += armor.getArmorWeight();
        }
    }

    public void addValidArmor(IVehicleArmor armor) {
        if (!this.validArmorTypes.contains(armor)) {
            this.validArmorTypes.add(armor);
        }
    }

    public void addValidUpgrade(IVehicleUpgradeType upgrade) {
        if (!this.validUpgrades.contains(upgrade)) {
            this.validUpgrades.add(upgrade);
        }
    }

    public float getScaledDamage(DamageSource src, float amt) {
        if (src.is(DamageType.EXPLOSIVE_MISSILE) || src.is(DamageTypeTags.IS_EXPLOSION)) {
            return amt * (1 - (vehicle.currentExplosionResist * 0.01f));
        } else if (src.is(DamageType.FIRE_MISSILE) || src.is(DamageTypeTags.IS_FIRE)) {
            return amt * (1 - (vehicle.currentFireResist * 0.01f));
        }
        return amt * (1 - (vehicle.currentGenericResist * 0.01f));
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        serializeUpgrades(tag);
        serializeInstalledArmors(tag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        deserializeUpgrades(tag);
        deserializeInstalledArmor(tag);
    }

    public boolean hasUpgrade(IVehicleUpgradeType upgrade) {
        return this.upgrades.contains(upgrade);
    }
}
