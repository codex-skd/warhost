package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeCatapultMobileTurret extends VehicleTypeCatapult {
    public VehicleTypeCatapultMobileTurret(int typeNum) {
        super(typeNum);
        this.configName = "catapult_mobile_turret";
        this.width = 2.7f;
        this.height = 2;
        this.baseStrafeSpeed = 1.5f;
        this.baseForwardSpeed = 4.0f * 0.05f;
        this.baseMissileVelocityMax = 30.f;
        this.turretVerticalOffset = 15 * 0.0625f;
        this.riderForwardsOffset = 0.8f;
        this.riderVerticalOffset = 0.65f;
        this.displayName = "item.vehicleSpawner.3";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.fullturret");
        this.storageBaySize = 0;
        this.armorBaySize = 3;
        this.upgradeBaySize = 3;
        this.yawAdjustable = true;
        this.drivable = true;
        this.riderSits = true;
        this.riderMovesWithTurret = true;
        this.turretRotationMax = 180.f;
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/catapult_mobile_turret_" + suffix + ".png");
    }
}
