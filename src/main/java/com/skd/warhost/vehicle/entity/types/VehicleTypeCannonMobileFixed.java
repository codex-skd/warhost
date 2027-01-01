package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.registry.UpgradeRegistry;

public class VehicleTypeCannonMobileFixed extends VehicleTypeCannon {
    public VehicleTypeCannonMobileFixed(int typeNum) {
        super(typeNum);
        this.configName = "cannon_mobile";
        this.displayName = "item.vehicleSpawner.11";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.gunpowder");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.width = 1.9f;
        this.height = 1.5f;
        this.baseForwardSpeed = 3.5f * 0.05f;
        this.baseStrafeSpeed = 1.5f;
        this.turretVerticalOffset = 14.5f * 0.0625f;
        this.riderSits = false;
        this.riderVerticalOffset = 0.35f;
        this.riderForwardsOffset = -2.45f;
        this.baseMissileVelocityMax = 38.f;
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }
}
