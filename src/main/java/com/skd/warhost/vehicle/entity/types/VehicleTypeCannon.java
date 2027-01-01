package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

public class VehicleTypeCannon extends VehicleType {
    public VehicleTypeCannon(int typeNum) {
        super(typeNum);
        configName = "cannon_base";
        baseHealth = AWVehicleStatics.vehicleStats.vehicleCannonHealth;
        vehicleMaterial = VehicleMaterial.materialIron;
        materialCount = 5;
        maxMissileWeight = 10.f;

        validAmmoTypes.add(AmmoRegistry.ammoIronShot5);
        validAmmoTypes.add(AmmoRegistry.ammoIronShot10);
        validAmmoTypes.add(AmmoRegistry.ammoGrapeShot5);
        validAmmoTypes.add(AmmoRegistry.ammoGrapeShot10);
        validAmmoTypes.add(AmmoRegistry.ammoCanisterShot5);
        validAmmoTypes.add(AmmoRegistry.ammoCanisterShot10);

        if (AWVehicleStatics.generalSettings.oversizeAmmoEnabled) {
            validAmmoTypes.add(AmmoRegistry.ammoIronShot15);
            validAmmoTypes.add(AmmoRegistry.ammoIronShot25);
            validAmmoTypes.add(AmmoRegistry.ammoGrapeShot15);
            validAmmoTypes.add(AmmoRegistry.ammoGrapeShot25);
            validAmmoTypes.add(AmmoRegistry.ammoCanisterShot15);
            validAmmoTypes.add(AmmoRegistry.ammoCanisterShot25);
        }

        ammoBySoldierRank.put(0, AmmoRegistry.ammoIronShot5);
        ammoBySoldierRank.put(1, AmmoRegistry.ammoIronShot5);
        ammoBySoldierRank.put(2, AmmoRegistry.ammoIronShot5);

        validUpgrades.add(UpgradeRegistry.pitchDownUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchUpUpgrade);
        validUpgrades.add(UpgradeRegistry.pitchExtUpgrade);
        validUpgrades.add(UpgradeRegistry.powerUpgrade);
        validUpgrades.add(UpgradeRegistry.reloadUpgrade);
        validUpgrades.add(UpgradeRegistry.aimUpgrade);

        validArmors.add(ArmorRegistry.armorStone);
        validArmors.add(ArmorRegistry.armorIron);
        validArmors.add(ArmorRegistry.armorObsidian);

        turretVerticalOffset = 11.5f * 0.0625f;
        storageBaySize = 0;
        accuracy = 0.98f;
        drivable = true;
        baseForwardSpeed = 0.f;
        baseStrafeSpeed = .75f;
        basePitchMax = 15;
        basePitchMin = -15;
        mountable = true;
        combatEngine = true;
        pitchAdjustable = true;
        powerAdjustable = false;
        yawAdjustable = false;

        baseMissileVelocityMax = 42.f;
        width = 2;
        height = 2;

        armorBaySize = 3;
        upgradeBaySize = 3;
        ammoBaySize = 6;
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/cannon_" + suffix + ".png");
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new CannonVarHelper(veh);
    }

    public class CannonVarHelper extends VehicleFiringVarsHelper {
        private int firingTicks = 0;

        private CannonVarHelper(VehicleBase vehicle) {
            super(vehicle);
        }

        @Override
        public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("fT", firingTicks);
            return tag;
        }

        @Override
        public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
        }

        @Override
        public void onFiringUpdate() {
            if (firingTicks == 0 && !vehicle.level().isClientSide()) {
                vehicle.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.50F, .25F);
                vehicle.playSound(SoundEvents.TNT_PRIMED, 1.0F, 0.5F);
            }
            firingTicks++;
            if (vehicle.level().isClientSide()) {
                vehicle.level().addParticle(ParticleTypes.SMOKE, vehicle.getX(), vehicle.getY() + 1.2d, vehicle.getZ(), 0.0D, 0.05D, 0.0D);
            }
            if (firingTicks > 10) {
                if (!vehicle.level().isClientSide()) {
                    vehicle.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.f, 1.f);
                }
                vehicle.firingHelper.startLaunching();
                firingTicks = 0;
            }
        }

        @Override
        public void onReloadUpdate() {
        }

        @Override
        public void onLaunchingUpdate() {
            vehicle.firingHelper.spawnMissile(0, 0, 0);
            vehicle.firingHelper.setFinishedLaunching();
        }

        @Override
        public void onReloadingFinished() {
            firingTicks = 0;
        }

        @Override
        public float getVar1() {
            return 0;
        }

        @Override
        public float getVar2() {
            return 0;
        }

        @Override
        public float getVar3() {
            return 0;
        }

        @Override
        public float getVar4() {
            return 0;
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
