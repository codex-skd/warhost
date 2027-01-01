package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.VehicleVarHelpers.DummyVehicleHelper;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeBoatTransport extends VehicleType {
    public VehicleTypeBoatTransport(int typeNum) {
        super(typeNum);
        this.configName = "boat_transport";
        baseHealth = AWVehicleStatics.vehicleStats.vehicleChestBoatHealth;
        this.vehicleMaterial = VehicleMaterial.materialWood;
        this.movementType = VehicleMovementType.WATER;
        this.materialCount = 5;
        this.validArmors.add(ArmorRegistry.armorStone);
        this.validArmors.add(ArmorRegistry.armorObsidian);
        this.validArmors.add(ArmorRegistry.armorIron);
        this.width = 2.7f;
        this.height = 1.4f;
        this.mountable = true;
        this.drivable = true;
        this.combatEngine = false;
        this.riderSits = true;
        this.riderForwardsOffset = 1.4f;
        this.riderVerticalOffset = 0.55f;
        this.baseStrafeSpeed = 2.f;
        this.baseForwardSpeed = 6.2f * 0.05f;
        this.ammoBaySize = 0;
        this.upgradeBaySize = 6;
        this.armorBaySize = 6;
        this.storageBaySize = 54 * 4;
        this.displayName = "item.vehicleSpawner.20";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noweapon");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.boat");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.storage");
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/boat_transport_" + suffix + ".png");
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new DummyVehicleHelper(veh);
    }
}
