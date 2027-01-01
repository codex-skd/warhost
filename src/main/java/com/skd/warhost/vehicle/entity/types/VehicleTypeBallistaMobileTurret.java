package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeBallistaMobileTurret extends VehicleTypeBallista {
    public VehicleTypeBallistaMobileTurret(int typeNum) {
        super(typeNum);
        this.configName = "ballista_mobile_turret";
        this.baseMissileVelocityMax = 37.f;
        this.width = 2.7f;
        this.height = 1.4f;
        this.armorBaySize = 3;
        this.upgradeBaySize = 3;
        this.ammoBaySize = 6;
        this.turretForwardsOffset = 1.f;
        this.turretVerticalOffset = 1.2f;
        this.riderForwardsOffset = -1.2f;
        this.riderVerticalOffset = 0.55f;
        this.riderSits = true;
        this.drivable = true;
        this.yawAdjustable = true;
        this.turretRotationMax = 360.f;
        this.displayName = "item.vehicleSpawner.7";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.fullturret");
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ballista_mobile_" + suffix + ".png");
    }
}
