package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.VehicleVarHelpers.CatapultVarHelper;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;

public class VehicleTypeCatapult extends VehicleType {
    public VehicleTypeCatapult(int typeNum) {
        super(typeNum);
        configName = "catapult_base";
        vehicleMaterial = VehicleMaterial.materialWood;
        materialCount = 5;
        maxMissileWeight = 10.f;
        baseHealth = AWVehicleStatics.vehicleStats.vehicleCatapultHealth;

        validAmmoTypes.add(AmmoRegistry.ammoStoneShot10);
        validAmmoTypes.add(AmmoRegistry.ammoStoneShot15);
        validAmmoTypes.add(AmmoRegistry.ammoFireShot10);
        validAmmoTypes.add(AmmoRegistry.ammoFireShot15);
        validAmmoTypes.add(AmmoRegistry.ammoPebbleShot10);
        validAmmoTypes.add(AmmoRegistry.ammoPebbleShot15);
        validAmmoTypes.add(AmmoRegistry.ammoClusterShot10);
        validAmmoTypes.add(AmmoRegistry.ammoClusterShot15);
        validAmmoTypes.add(AmmoRegistry.ammoExplosive10);
        validAmmoTypes.add(AmmoRegistry.ammoExplosive15);
        validAmmoTypes.add(AmmoRegistry.ammoHE10);
        validAmmoTypes.add(AmmoRegistry.ammoHE15);
        validAmmoTypes.add(AmmoRegistry.ammoNapalm10);
        validAmmoTypes.add(AmmoRegistry.ammoNapalm15);

        if (AWVehicleStatics.generalSettings.oversizeAmmoEnabled) {
            validAmmoTypes.add(AmmoRegistry.ammoStoneShot30);
            validAmmoTypes.add(AmmoRegistry.ammoStoneShot45);
            validAmmoTypes.add(AmmoRegistry.ammoFireShot30);
            validAmmoTypes.add(AmmoRegistry.ammoFireShot45);
            validAmmoTypes.add(AmmoRegistry.ammoPebbleShot30);
            validAmmoTypes.add(AmmoRegistry.ammoPebbleShot45);
            validAmmoTypes.add(AmmoRegistry.ammoClusterShot30);
            validAmmoTypes.add(AmmoRegistry.ammoClusterShot45);
            validAmmoTypes.add(AmmoRegistry.ammoExplosive30);
            validAmmoTypes.add(AmmoRegistry.ammoExplosive45);
            validAmmoTypes.add(AmmoRegistry.ammoHE30);
            validAmmoTypes.add(AmmoRegistry.ammoHE45);
        }

        ammoBySoldierRank.put(0, AmmoRegistry.ammoStoneShot10);
        ammoBySoldierRank.put(1, AmmoRegistry.ammoStoneShot10);
        ammoBySoldierRank.put(2, AmmoRegistry.ammoStoneShot10);

        validArmors.add(ArmorRegistry.armorStone);
        validArmors.add(ArmorRegistry.armorObsidian);
        validArmors.add(ArmorRegistry.armorIron);

        mountable = true;
        combatEngine = true;
        powerAdjustable = true;
        pitchAdjustable = false;
        accuracy = 0.95f;
        baseStrafeSpeed = 2.f;
        baseForwardSpeed = 6.f * 0.05f;
        basePitchMax = 20;
        basePitchMin = 20;

        validUpgrades.add(UpgradeRegistry.aimUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchDownUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchUpUpgrade);
        validUpgrades.add(UpgradeRegistry.powerUpgrade);
        validUpgrades.add(UpgradeRegistry.reloadUpgrade);

        width = 2;
        height = 2;
        baseMissileVelocityMax = 32.f;
        missileVerticalOffset = 0;
        missileForwardsOffset = -2.0f;
        riderForwardsOffset = 1.2f;
        riderVerticalOffset = 0.55f;
        displayName = "Catapult";
        storageBaySize = 0;
        armorBaySize = 3;
        upgradeBaySize = 3;
        yawAdjustable = false;
        drivable = false;
        riderSits = true;
        riderMovesWithTurret = false;
    }

    @Override
    public void playFiringSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.CATAPULT_LAUNCH.get(), 6, 1);
    }

    @Override
    public void playReloadSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.CATAPULT_RELOAD.get(), 1, 1);
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new CatapultVarHelper(veh);
    }
}
