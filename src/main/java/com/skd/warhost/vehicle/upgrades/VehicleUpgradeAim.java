package com.skd.warhost.vehicle.upgrades;

import com.skd.warhost.vehicle.entity.VehicleBase;

public class VehicleUpgradeAim extends VehicleUpgradeBase {
    public VehicleUpgradeAim() {
        super("vehicle_upgrade_aim");
    }

    @Override
    public void applyVehicleEffects(VehicleBase vehicle) {
        float adj = 1 - vehicle.currentAccuracy;
        vehicle.currentAccuracy += adj * .5f;
        if (vehicle.currentAccuracy > 1) {
            vehicle.currentAccuracy = 1;
        }
    }
}
