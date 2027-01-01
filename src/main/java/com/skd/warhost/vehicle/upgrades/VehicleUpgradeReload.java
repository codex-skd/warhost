package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;

public class VehicleUpgradeReload extends VehicleUpgradeBase {
    public VehicleUpgradeReload() {
        super("vehicle_upgrade_reload");
    }

    @Override
    public void applyVehicleEffects(VehicleBase vehicle) {
        vehicle.currentReloadTicks *= 0.9f;
    }
}
