package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public class VehicleTypeTrebuchetLarge extends VehicleType {
    public VehicleTypeTrebuchetLarge(int typeNum) {
        super(typeNum);
        configName = "trebuchet_giant";
        vehicleMaterial = VehicleMaterial.materialWood;
        materialCount = 20;
        maxMissileWeight = 30.f;
        baseHealth = AWVehicleStatics.vehicleStats.vehicleGiantTrebuchetHealth;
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

        ammoBySoldierRank.put(0, AmmoRegistry.ammoStoneShot30);
        ammoBySoldierRank.put(1, AmmoRegistry.ammoStoneShot30);
        ammoBySoldierRank.put(2, AmmoRegistry.ammoStoneShot30);

        validArmors.add(ArmorRegistry.armorStone);
        validArmors.add(ArmorRegistry.armorIron);
        validArmors.add(ArmorRegistry.armorObsidian);

        validUpgrades.add(UpgradeRegistry.pitchDownUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchUpUpgrade);
        validUpgrades.add(UpgradeRegistry.powerUpgrade);
        validUpgrades.add(UpgradeRegistry.reloadUpgrade);
        validUpgrades.add(UpgradeRegistry.aimUpgrade);

        displayName = "item.vehicleSpawner.16";
        displayTooltip.add("item.vehicleSpawner.tooltip.weight");
        displayTooltip.add("item.vehicleSpawner.tooltip.fixed");
        displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        displayTooltip.add("item.vehicleSpawner.tooltip.large");

        pitchAdjustable = false;
        powerAdjustable = true;
        yawAdjustable = false;
        mountable = true;
        combatEngine = true;
        drivable = true;
        riderSits = false;
        riderMovesWithTurret = false;

        width = 2 * 2.5f;
        height = 2 * 2.5f;
        riderForwardsOffset = 1.425f * 2.5f;
        riderVerticalOffset = 0.35f;
        baseMissileVelocityMax = 50.f;
        turretVerticalOffset = (34.f + 67.5f + 24.0f) * 0.0625f * 2.5f;

        baseForwardSpeed = 0.f;
        baseStrafeSpeed = 0.5f;
        ammoBaySize = 6;
        armorBaySize = 6;
        upgradeBaySize = 6;
        storageBaySize = 0;
        accuracy = 0.85f;

        basePitchMax = 70.f;
        basePitchMin = 70.f;
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new TrebuchetLargeVarHelper(veh);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/trebuchet_" + suffix + ".png");
    }

    @Override
    public void playFiringSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.GIANT_TREBUCHET_LAUNCH.get(), 6, 1);
    }

    @Override
    public void playReloadSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.TREBUCHET_RELOAD.get(), 1, 1);
    }

    public class TrebuchetLargeVarHelper extends VehicleFiringVarsHelper {
        private float armAngle = -27.f;
        private float armSpeed = 0.f;
        private float stringAngle = -64.f;
        private float stringSpeed = 0.f;

        private TrebuchetLargeVarHelper(VehicleBase vehicle) {
            super(vehicle);
        }

        @Override
        public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("aA", armAngle);
            tag.putFloat("aS", armSpeed);
            tag.putFloat("sA", stringAngle);
            tag.putFloat("sS", stringSpeed);
            return tag;
        }

        @Override
        public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
            armAngle = tag.getFloat("aA");
            armSpeed = tag.getFloat("aS");
            stringAngle = tag.getFloat("sA");
            stringSpeed = tag.getFloat("sS");
        }

        @Override
        public void onFiringUpdate() {
            float increment = (90.f + 27.f) / 20.f;
            armAngle += increment;
            armSpeed = increment;
            stringAngle += 1.3162316f * increment;
            stringSpeed = 1.3162316f * increment;
            if (armAngle >= 90) {
                armSpeed = 0;
                armAngle = 90.f;
                stringAngle = 90.f;
                stringSpeed = 0.f;
                vehicle.firingHelper.startLaunching();
            }
        }

        @Override
        public void onReloadUpdate() {
            float increment = (90.f + 27.f) / (float) vehicle.currentReloadTicks;
            if (armAngle > -27) {
                armAngle -= increment;
                armSpeed = -increment;
                stringAngle -= 1.3162316f * increment;
                stringSpeed = -1.3162316f * increment;
            } else {
                armAngle = -27;
                armSpeed = 0;
                stringAngle = -64.f;
                stringSpeed = 0.f;
            }
        }

        @Override
        public void onLaunchingUpdate() {
            vehicle.firingHelper.spawnMissilesByWeightCount(0, 0, 0);
            vehicle.firingHelper.setFinishedLaunching();
        }

        @Override
        public void onReloadingFinished() {
            armAngle = -27;
            armSpeed = 0;
            stringAngle = -64.f;
            stringSpeed = 0.f;
        }

        @Override
        public float getVar1() {
            return armAngle;
        }

        @Override
        public float getVar2() {
            return armSpeed;
        }

        @Override
        public float getVar3() {
            return stringAngle;
        }

        @Override
        public float getVar4() {
            return stringSpeed;
        }

        @Override
        public float getVar5() {
            return 0;
        }

        @Override
        public float getVar6() {
            return 0;
        }

        @Override
        public float getVar7() {
            return 0;
        }

        @Override
        public float getVar8() {
            return 0;
        }
    }
}
