package com.skd.warhost.vehicle.entity.types;

import net.minecraft.resources.ResourceLocation;

public class VehicleTypeBallistaStandTurret extends VehicleTypeBallista {
    public VehicleTypeBallistaStandTurret(int typeNum) {
        super(typeNum);
        configName = "ballista_stand_turret";
        baseMissileVelocityMax = 42.f;
        width = 1.2f;
        height = 1.4f;
        armorBaySize = 4;
        upgradeBaySize = 4;
        turretVerticalOffset = 18.f * 0.0625f;
        riderForwardsOffset = -1.8f;
        riderVerticalOffset = 0.35f;
        riderSits = false;
        drivable = true;
        baseForwardSpeed = 0.f;
        baseStrafeSpeed = 1f;
        riderMovesWithTurret = true;
        yawAdjustable = true;
        turretRotationMax = 45.f;
        displayName = "item.vehicleSpawner.5";
        displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        displayTooltip.add("item.vehicleSpawner.tooltip.fixed");
        displayTooltip.add("item.vehicleSpawner.tooltip.midturret");
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ballista_stand_" + suffix + ".png");
    }
}
