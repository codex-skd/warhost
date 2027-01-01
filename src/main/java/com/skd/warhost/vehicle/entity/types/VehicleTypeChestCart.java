package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.VehicleVarHelpers.DummyVehicleHelper;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeChestCart extends VehicleType {
    public VehicleTypeChestCart(int typeNum) {
        super(typeNum);
        this.configName = "chest_cart";
        this.vehicleMaterial = VehicleMaterial.materialWood;
        this.materialCount = 3;
        baseHealth = AWVehicleStatics.vehicleStats.vehicleChestCartHealth;
        this.validArmors.add(ArmorRegistry.armorStone);
        this.validArmors.add(ArmorRegistry.armorObsidian);
        this.validArmors.add(ArmorRegistry.armorIron);
        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
        this.width = 2.7f;
        this.height = 1.8f;
        this.mountable = true;
        this.drivable = true;
        this.combatEngine = false;
        this.riderSits = false;
        this.pilotableBySoldiers = false;
        this.riderVerticalOffset = 0.35f;
        this.riderForwardsOffset = 2.85f;
        this.baseForwardSpeed = 3.7f * 0.05f;
        this.baseStrafeSpeed = 1.75f;
        this.ammoBaySize = 0;
        this.upgradeBaySize = 6;
        this.armorBaySize = 6;
        this.storageBaySize = 54 * 4;
        this.displayName = "item.vehicleSpawner.17";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noweapon");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.storage");
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new DummyVehicleHelper(veh);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/chest_cart_" + suffix + ".png");
    }
}
