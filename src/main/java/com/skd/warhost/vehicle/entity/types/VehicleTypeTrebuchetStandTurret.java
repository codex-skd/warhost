package com.skd.warhost.vehicle.entity.types;

import net.minecraft.resources.ResourceLocation;

public class VehicleTypeTrebuchetStandTurret extends VehicleTypeTrebuchet {
    public VehicleTypeTrebuchetStandTurret(int typeNum) {
        super(typeNum);
        this.configName = "trebuchet_stand_turret";
        this.displayName = "item.vehicleSpawner.14";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.weight");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.fixed");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.midturret");
        this.width = 2.7f;
        this.height = 2.7f;
        this.yawAdjustable = true;
        this.riderMovesWithTurret = true;
        this.riderSits = true;
        this.turretRotationMax = 45;
        this.riderForwardsOffset = 1.275f;
        this.riderVerticalOffset = 0.55f;
        this.turretVerticalOffset = (34.f + 67.5f + 24.0f + 9.5f) * 0.0625f;
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/trebuchet_mobile_" + suffix + ".png");
    }
}
