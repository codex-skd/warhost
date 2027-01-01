package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.VehicleVarHelpers.BallistaVarHelper;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;

public abstract class VehicleTypeBallista extends VehicleType {
    public VehicleTypeBallista(int typeNum) {
        super(typeNum);
        configName = "ballista_base";
        vehicleMaterial = VehicleMaterial.materialWood;
        materialCount = 5;
        baseHealth = AWVehicleStatics.vehicleStats.vehicleBallistaHealth;
        maxMissileWeight = 2.f;

        validAmmoTypes.add(AmmoRegistry.ammoBallistaBolt);
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBoltFlame);
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBoltExplosive);
        validAmmoTypes.add(AmmoRegistry.ammoBallistaBoltIron);

        ammoBySoldierRank.put(0, AmmoRegistry.ammoBallistaBolt);
        ammoBySoldierRank.put(1, AmmoRegistry.ammoBallistaBolt);
        ammoBySoldierRank.put(2, AmmoRegistry.ammoBallistaBoltFlame);

        validUpgrades.add(UpgradeRegistry.pitchDownUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchUpUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchExtUpgrade);
        validUpgrades.add(UpgradeRegistry.powerUpgrade);
        validUpgrades.add(UpgradeRegistry.reloadUpgrade);
        validUpgrades.add(UpgradeRegistry.aimUpgrade);

        validArmors.add(ArmorRegistry.armorStone);
        validArmors.add(ArmorRegistry.armorObsidian);
        validArmors.add(ArmorRegistry.armorIron);

        storageBaySize = 0;
        accuracy = 0.98f;
        baseStrafeSpeed = 2.25f;
        baseForwardSpeed = 4.f * 0.05f;
        basePitchMax = 15;
        basePitchMin = -15;
        mountable = true;
        combatEngine = true;
        pitchAdjustable = true;
        powerAdjustable = false;

        baseMissileVelocityMax = 42.f;
        width = 2;
        height = 2;

        armorBaySize = 3;
        upgradeBaySize = 3;
        ammoBaySize = 6;

        drivable = false;
        yawAdjustable = false;
        turretRotationMax = 360.f;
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
