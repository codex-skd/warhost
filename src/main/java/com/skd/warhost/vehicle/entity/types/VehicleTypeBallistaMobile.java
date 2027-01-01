package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeBallistaMobile extends VehicleTypeBallista {
    public VehicleTypeBallistaMobile(int typeNum) {
        super(typeNum);
        this.configName = "ballista_mobile";
        this.baseMissileVelocityMax = 42.f;
        this.width = 2.7f;
        this.height = 1.4f;
        this.armorBaySize = 3;
        this.upgradeBaySize = 3;
        this.baseStrafeSpeed = 1.7f;
        this.baseForwardSpeed = 4.2f * 0.05f;
        this.turretForwardsOffset = 1.f;
        this.turretVerticalOffset = 1.2f;
        this.riderForwardsOffset = -1.2f;
        this.riderVerticalOffset = 0.55f;
        this.riderSits = true;
        this.drivable = true;
        this.yawAdjustable = false;
        this.turretRotationMax = 0.f;
        this.displayName = "item.vehicleSpawner.6";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ballista_mobile_" + suffix + ".png");
    }
}
