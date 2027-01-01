package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;

public class VehicleUpgradeTurretPitch extends VehicleUpgradeBase {
    public VehicleUpgradeTurretPitch() {
        super("vehicle_upgrade_turret_pitch");
    }

    @Override
    public void applyVehicleEffects(VehicleBase vehicle) {
        if (vehicle.canAimPitch()) {
            vehicle.currentTurretPitchMax += 3;
            vehicle.currentTurretPitchMin -= 3;
        }
    }
}
