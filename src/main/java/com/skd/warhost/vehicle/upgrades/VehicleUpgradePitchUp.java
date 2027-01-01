package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;

public class VehicleUpgradePitchUp extends VehicleUpgradeBase {
    public VehicleUpgradePitchUp() {
        super("vehicle_upgrade_pitch_up");
    }

    @Override
    public void applyVehicleEffects(VehicleBase vehicle) {
        vehicle.currentTurretPitchMax += 3;
        vehicle.currentTurretPitchMin += 3;
        if (vehicle.localTurretPitch < vehicle.currentTurretPitchMin) {
            vehicle.localTurretPitch = vehicle.currentTurretPitchMin;
        }
        if (vehicle.localTurretPitch > vehicle.currentTurretPitchMax) {
            vehicle.localTurretPitch = vehicle.currentTurretPitchMax;
        }
    }
}
