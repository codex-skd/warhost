package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.registry.UpgradeRegistry;

public class VehicleTypeTrebuchetMobileFixed extends VehicleTypeTrebuchet {
    public VehicleTypeTrebuchetMobileFixed(int typeNum) {
        super(typeNum);
        this.configName = "trebuchet_mobile";
        this.displayName = "item.vehicleSpawner.15";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.weight");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.width = 2.7f;
        this.height = 2.7f;
        this.baseForwardSpeed = 3.7f * 0.05f;
        this.baseStrafeSpeed = 1.0f;
        this.riderSits = true;
        this.riderForwardsOffset = 1.275f;
        this.riderVerticalOffset = 0.65f;
        this.turretVerticalOffset = (34.f + 67.5f + 24.0f + 12.f) * 0.0625f;
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }
}
