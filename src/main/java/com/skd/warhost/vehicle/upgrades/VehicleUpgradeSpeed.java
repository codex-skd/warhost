package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;

public class VehicleUpgradeSpeed extends VehicleUpgradeBase {
    public VehicleUpgradeSpeed() {
        super("vehicle_upgrade_speed");
    }

    @Override
    public void applyVehicleEffects(VehicleBase vehicle) {
        vehicle.currentForwardSpeedMax += 0.25f * 0.05f;
    }
}
