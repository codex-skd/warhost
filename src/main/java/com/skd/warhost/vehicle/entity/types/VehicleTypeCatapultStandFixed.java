package com.skd.warhost.vehicle.entity.types;

import net.minecraft.resources.ResourceLocation;

public class VehicleTypeCatapultStandFixed extends VehicleTypeCatapult {
    public VehicleTypeCatapultStandFixed(int typeNum) {
        super(typeNum);
        configName = "catapult_stand";
        width = 2;
        height = 1.7f;
        baseMissileVelocityMax = 37.f;
        turretVerticalOffset = 3 * 0.0625f;
        riderForwardsOffset = 1.2f;
        riderVerticalOffset = 0.0f;
        displayName = "item.vehicleSpawner.0";
        displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        displayTooltip.add("item.vehicleSpawner.tooltip.fixed");
        displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        storageBaySize = 0;
        armorBaySize = 4;
        upgradeBaySize = 4;
        yawAdjustable = false;
        drivable = true;
        baseForwardSpeed = 0.f;
        baseStrafeSpeed = .75f;
        riderSits = true;
        riderMovesWithTurret = false;
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/catapult_stand_fixed_" + suffix + ".png");
    }
}
