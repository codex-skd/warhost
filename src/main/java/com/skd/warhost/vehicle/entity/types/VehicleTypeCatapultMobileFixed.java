package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeCatapultMobileFixed extends VehicleTypeCatapult {
    public VehicleTypeCatapultMobileFixed(int typeNum) {
        super(typeNum);
        this.configName = "catapult_mobile";
        this.width = 2.7f;
        this.height = 2;
        this.baseStrafeSpeed = 1.7f;
        this.baseForwardSpeed = 4.2f * 0.05f;
        this.baseMissileVelocityMax = 32.f;
        this.turretVerticalOffset = 0.9375f;
        this.riderForwardsOffset = 1.2f;
        this.riderVerticalOffset = 0.55f;
        this.displayName = "item.vehicleSpawner.2";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.storageBaySize = 0;
        this.armorBaySize = 3;
        this.upgradeBaySize = 3;
        this.yawAdjustable = false;
        this.drivable = true;
        this.riderSits = true;
        this.riderMovesWithTurret = false;
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/catapult_mobile_fixed_" + suffix + ".png");
    }
}
