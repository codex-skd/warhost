package com.skd.warhost.vehicle.registry;

import com.skd.warhost.vehicle.item.ItemUpgrade;
import com.skd.warhost.vehicle.upgrades.IVehicleUpgradeType;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradeAim;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradePitchDown;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradePitchUp;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradePower;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradeReload;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradeSpeed;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradeTurretPitch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import com.skd.warhost.core.registry.compat.DeferredHolder;

public final class UpgradeRegistry {
    public static IVehicleUpgradeType speedUpgrade;
    public static IVehicleUpgradeType aimUpgrade;
    public static IVehicleUpgradeType reloadUpgrade;
    public static IVehicleUpgradeType powerUpgrade;
    public static IVehicleUpgradeType pitchExtUpgrade;
    public static IVehicleUpgradeType pitchUpUpgrade;
    public static IVehicleUpgradeType pitchDownUpgrade;

    private static final Map<ResourceLocation, IVehicleUpgradeType> upgradeInstances = new HashMap<>();
    private static final Map<ResourceLocation, DeferredHolder<net.minecraft.world.item.Item, ItemUpgrade>> upgradeItems = new HashMap<>();

    private UpgradeRegistry() {
    }

    public static Collection<IVehicleUpgradeType> getUpgradeList() {
        return upgradeInstances.values();
    }

    public static void registerUpgrades() {
        speedUpgrade = registerUpgrade(new VehicleUpgradeSpeed());
        aimUpgrade = registerUpgrade(new VehicleUpgradeAim());
        reloadUpgrade = registerUpgrade(new VehicleUpgradeReload());
        powerUpgrade = registerUpgrade(new VehicleUpgradePower());
        pitchExtUpgrade = registerUpgrade(new VehicleUpgradeTurretPitch());
        pitchUpUpgrade = registerUpgrade(new VehicleUpgradePitchUp());
        pitchDownUpgrade = registerUpgrade(new VehicleUpgradePitchDown());
    }

    private static IVehicleUpgradeType registerUpgrade(IVehicleUpgradeType upgrade) {
        upgradeInstances.put(upgrade.getRegistryName(), upgrade);
        upgradeItems.put(upgrade.getRegistryName(),
                com.skd.warhost.vehicle.init.AWVehicleItems.registerUpgradeItem(upgrade.getRegistryName().getPath()));
        return upgrade;
    }

    public static Optional<IVehicleUpgradeType> getUpgrade(ResourceLocation type) {
        return Optional.ofNullable(upgradeInstances.get(type));
    }

    public static Optional<IVehicleUpgradeType> getUpgrade(ItemStack stack) {
        return Optional.ofNullable(upgradeInstances.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public static ItemUpgrade getItem(IVehicleUpgradeType upgrade) {
        var holder = upgradeItems.get(upgrade.getRegistryName());
        return holder == null ? null : holder.get();
    }
}
