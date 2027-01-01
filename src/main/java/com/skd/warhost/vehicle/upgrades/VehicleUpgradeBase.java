package com.skd.warhost.vehicle.upgrades;

import net.minecraft.resources.ResourceLocation;

public abstract class VehicleUpgradeBase implements IVehicleUpgradeType {
    private final ResourceLocation registryName;

    public VehicleUpgradeBase(String name) {
        registryName = ResourceLocation.fromNamespaceAndPath("warhost", name);
    }

    @Override
    public ResourceLocation getRegistryName() {
        return registryName;
    }
}
