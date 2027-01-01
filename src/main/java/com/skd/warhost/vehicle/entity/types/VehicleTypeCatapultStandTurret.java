package com.skd.warhost.vehicle.entity.types;

import net.minecraft.resources.ResourceLocation;

public class VehicleTypeCatapultStandTurret extends VehicleTypeCatapult {
    public VehicleTypeCatapultStandTurret(int typeNum) {
        super(typeNum);
        configName = "catapult_stand_turret";
        width = 2.7f;
        height = 2.f;
        baseMissileVelocityMax = 32.f;
        turretVerticalOffset = 0.4f;
        riderForwardsOffset = 1.2f;
        riderVerticalOffset = 0.55f;
        displayName = "item.vehicleSpawner.1";
        displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        displayTooltip.add("item.vehicleSpawner.tooltip.fixed");
        displayTooltip.add("item.vehicleSpawner.tooltip.midturret");
        storageBaySize = 0;
        armorBaySize = 4;
        upgradeBaySize = 4;
        yawAdjustable = true;
        baseForwardSpeed = 0.f;
        baseStrafeSpeed = .75f;
        turretRotationMax = 45.f;
        drivable = true;
        riderSits = true;
        riderMovesWithTurret = true;
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/catapult_stand_turret_" + suffix + ".png");
    }
}
