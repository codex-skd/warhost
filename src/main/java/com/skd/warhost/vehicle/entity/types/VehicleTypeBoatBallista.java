package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.VehicleVarHelpers.BallistaVarHelper;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeBoatBallista extends VehicleType {
    public VehicleTypeBoatBallista(int typeNum) {
        super(typeNum);
        configName = "boat_ballista";
        baseHealth = AWVehicleStatics.vehicleStats.vehicleBallistaBoatHealth;
        vehicleMaterial = VehicleMaterial.materialWood;
        materialCount = 5;
        movementType = VehicleMovementType.WATER;

        maxMissileWeight = 2.f;
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBolt);
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBoltFlame);
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBoltExplosive);
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBoltIron);

        ammoBySoldierRank.put(0, AmmoRegistry.ammoBallistaBolt);
        ammoBySoldierRank.put(1, AmmoRegistry.ammoBallistaBolt);
        ammoBySoldierRank.put(2, AmmoRegistry.ammoBallistaBoltFlame);

        validUpgrades.add(UpgradeRegistry.speedUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchDownUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchUpUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchExtUpgrade);
        validUpgrades.add(UpgradeRegistry.powerUpgrade);
        validUpgrades.add(UpgradeRegistry.reloadUpgrade);
        validUpgrades.add(UpgradeRegistry.aimUpgrade);

        validArmors.add(ArmorRegistry.armorStone);
        validArmors.add(ArmorRegistry.armorObsidian);
        validArmors.add(ArmorRegistry.armorIron);

        armorBaySize = 3;
        upgradeBaySize = 3;
        ammoBaySize = 6;
        storageBaySize = 0;

        width = 2.7f;
        height = 1.4f;

        baseStrafeSpeed = 2.f;
        baseForwardSpeed = 6.2f * 0.05f;

        turretForwardsOffset = 23 * 0.0625f;
        turretVerticalOffset = 1.325f;
        accuracy = 0.98f;
        basePitchMax = 15;
        basePitchMin = -15;
        baseMissileVelocityMax = 42.f;

        riderForwardsOffset = -1.0f;
        riderVerticalOffset = 0.55f;
        riderSits = true;

        mountable = true;
        drivable = true;
        combatEngine = true;

        pitchAdjustable = true;
        powerAdjustable = false;
        yawAdjustable = true;
        turretRotationMax = 360.f;
        displayName = "item.vehicleSpawner.18";
        displayTooltip.add("item.vehicleSpawner.tooltip.torsion");
        displayTooltip.add("item.vehicleSpawner.tooltip.boat");
        displayTooltip.add("item.vehicleSpawner.tooltip.fullturret");
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/boat_ballista_" + suffix + ".png");
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new BallistaVarHelper(veh);
    }

    @Override
    public void playReloadSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.BALLISTA_RELOAD.get(), 1, 1);
    }

    @Override
    public void playFiringSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.BALLISTA_LAUNCH.get(), 6, 1);
    }
}
