package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.resources.ResourceLocation;

public interface IVehicleUpgradeType {
    ResourceLocation getRegistryName();

    void applyVehicleEffects(VehicleBase vehicle);
}
