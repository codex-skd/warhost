package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;

public class VehicleUpgradePower extends VehicleUpgradeBase {
    public VehicleUpgradePower() {
        super("vehicle_upgrade_power");
    }

    @Override
    public void applyVehicleEffects(VehicleBase vehicle) {
        vehicle.currentLaunchSpeedPowerMax *= 1.1f;
    }
}
