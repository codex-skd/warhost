package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.armors.IVehicleArmor;
import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.entity.materials.IVehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleEntities;
import com.skd.warhost.vehicle.init.AWVehicleItems;
import com.skd.warhost.vehicle.item.VehicleItemData;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.upgrades.IVehicleUpgradeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class VehicleType implements IVehicleType {
    public static final IVehicleType[] vehicleTypes = new IVehicleType[1024];

    public float width = 2;
    public float height = 2;
    public float weight = 1000;

    private final int vehicleType;
    public IVehicleMaterial vehicleMaterial = null;
    public boolean mountable = false;
    public boolean drivable = false;
    public boolean combatEngine = false;
    public boolean yawAdjustable = false;
    public boolean pitchAdjustable = false;
    public boolean powerAdjustable = false;
    public boolean pilotableBySoldiers = true;

    public float turretForwardsOffset = 0.f;
    public float turretHorizontalOffset = 0.f;
    public float turretVerticalOffset = 0.f;
    public float missileForwardsOffset = 0.f;
    public float missileHorizontalOffset = 0.f;
    public float missileVerticalOffset = 0.f;
    public float riderForwardsOffset = 0.f;
    public float riderHorizontalOffset = 0.f;
    public float riderVerticalOffset = 0.f;
    public boolean riderSits = true;
    public boolean riderMovesWithTurret = false;

    public float minAttackDistance = 5.f;

    public float baseForwardSpeed;
    public float baseStrafeSpeed;

    public float basePitchMin;
    public float basePitchMax;

    public float turretRotationMax;
    public float baseMissileVelocityMax;
    public float baseHealth = 100;

    public float maxMissileWeight = 10;

    public float accuracy = 1.f;

    public String displayName = "AWVehicleBase";
    public List<String> displayTooltip = new ArrayList<>();

    public List<IAmmo> validAmmoTypes = new ArrayList<>();
    public List<IVehicleUpgradeType> validUpgrades = new ArrayList<>();
    public List<IVehicleArmor> validArmors = new ArrayList<>();
    public Map<Integer, IAmmo> ammoBySoldierRank = new HashMap<>();

    int storageBaySize = 0;
    int ammoBaySize = 6;
    int upgradeBaySize = 3;
    int armorBaySize = 3;

    public int materialCount = 1;
    String iconTexture = "foo.png";
    protected String configName = "none";
    protected boolean enabled = true;
    protected boolean enabledForCrafting = true;
    protected boolean enabledForLoot = true;

    protected VehicleMovementType movementType = VehicleMovementType.GROUND;

    public VehicleType(int typeNum) {
        this.vehicleType = typeNum;
        vehicleTypes[typeNum] = this;
    }

    @Override
    public VehicleMovementType getMovementType() {
        return this.movementType;
    }

    @Override
    public IAmmo getAmmoForSoldierRank(int rank) {
        if (this.ammoBySoldierRank.containsKey(rank)) {
            return this.ammoBySoldierRank.get(rank);
        }
        List<IAmmo> ammos = this.getValidAmmoTypes();
        return ammos.isEmpty() ? null : ammos.get(0);
    }

    @Override
    public boolean canSoldiersPilot() {
        return this.pilotableBySoldiers;
    }

    @Override
    public void setEnabled(boolean val) {
        this.enabled = val;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public String getConfigName() {
        return configName;
    }

    @Override
    public int getGlobalVehicleType() {
        return this.vehicleType;
    }

    @Override
    public IVehicleMaterial getMaterialType() {
        return this.vehicleMaterial;
    }

    @Override
    public boolean isMountable() {
        return this.mountable;
    }

    @Override
    public boolean isDrivable() {
        return this.drivable;
    }

    @Override
    public boolean isCombatEngine() {
        return this.combatEngine;
    }

    @Override
    public boolean canAdjustYaw() {
        return this.yawAdjustable;
    }

    @Override
    public boolean canAdjustPitch() {
        return pitchAdjustable;
    }

    @Override
    public boolean canAdjustPower() {
        return powerAdjustable;
    }

    @Override
    public float getRiderForwardsOffset() {
        return this.riderForwardsOffset;
    }

    @Override
    public float getRiderHorizontalOffset() {
        return this.riderHorizontalOffset;
    }

    @Override
    public float getRiderVerticalOffest() {
        return this.riderVerticalOffset;
    }

    @Override
    public float getMinAttackDistance() {
        return this.minAttackDistance;
    }

    @Override
    public float getBaseForwardSpeed() {
        return this.baseForwardSpeed;
    }

    @Override
    public float getBaseStrafeSpeed() {
        return this.baseStrafeSpeed;
    }

    @Override
    public float getBasePitchMin() {
        return this.basePitchMin;
    }

    @Override
    public float getBasePitchMax() {
        return this.basePitchMax;
    }

    @Override
    public float getBaseHealth() {
        return this.baseHealth;
    }

    @Override
    public float getWidth() {
        return this.width;
    }

    @Override
    public float getHeight() {
        return this.height;
    }

    @Override
    public String getLocalizedName() {
        return Component.translatable(this.getDisplayName() + ".name").getString();
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/missing.png");
    }

    @Override
    public float getMissileForwardsOffset() {
        return this.missileForwardsOffset;
    }

    @Override
    public float getMissileHorizontalOffset() {
        return this.missileHorizontalOffset;
    }

    @Override
    public float getMissileVerticalOffset() {
        return this.missileVerticalOffset;
    }

    @Override
    public float getBaseWeight() {
        return this.weight;
    }

    @Override
    public float getBaseTurretRotationAmount() {
        return this.turretRotationMax;
    }

    @Override
    public float getBaseMissileVelocityMax() {
        return this.baseMissileVelocityMax;
    }

    @Override
    public boolean isAmmoValidForInventory(IAmmo ammo) {
        return this.validAmmoTypes.contains(ammo);
    }

    @Override
    public boolean isUpgradeValid(IVehicleUpgradeType upgrade) {
        return this.validUpgrades.contains(upgrade);
    }

    @Override
    public float getBaseAccuracy() {
        return this.accuracy;
    }

    @Override
    public List<IAmmo> getValidAmmoTypes() {
        return this.validAmmoTypes;
    }

    @Override
    public List<IVehicleUpgradeType> getValidUpgrades() {
        return this.validUpgrades;
    }

    @Override
    public boolean isArmorValid(IVehicleArmor armor) {
        return this.validArmors.contains(armor);
    }

    @Override
    public List<IVehicleArmor> getValidArmors() {
        return this.validArmors;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public List<String> getDisplayTooltip() {
        return displayTooltip;
    }

    @Override
    public ItemStack getStackForLevel(int level) {
        ItemStack stack = new ItemStack(AWVehicleItems.SPAWNER.get());
        CompoundTag spawnData = new CompoundTag();
        spawnData.putInt(VehicleItemData.LEVEL_TAG, level);
        spawnData.putInt(VehicleItemData.VEHICLE_TYPE_TAG, this.getGlobalVehicleType());
        VehicleItemData.putSpawnData(stack, spawnData);
        VehicleItemData.setModelVariant(stack, this.getGlobalVehicleType() * 5 + level);
        return stack;
    }

    @Override
    public int getStorageBaySize() {
        return this.storageBaySize;
    }

    @Override
    public int getAmmoBaySize() {
        return this.ammoBaySize;
    }

    @Override
    public int getArmorBaySize() {
        return this.armorBaySize;
    }

    @Override
    public int getUpgradeBaySize() {
        return this.upgradeBaySize;
    }

    @Override
    public float getMaxMissileWeight() {
        return this.maxMissileWeight;
    }

    @Override
    public boolean shouldRiderSit() {
        return this.riderSits;
    }

    public static IVehicleType getVehicleType(int num) {
        if (num >= 0 && num < vehicleTypes.length) {
            return vehicleTypes[num];
        }
        return null;
    }

    public static Optional<VehicleBase> getVehicleForType(@Nullable Level level, int type, int materialLevel) {
        if (level != null && type >= 0 && type < vehicleTypes.length && vehicleTypes[type] != null && vehicleTypes[type].isEnabled()) {
            IVehicleType vehType = getVehicleType(type);
            VehicleBase vehicle = AWVehicleEntities.VEHICLE.get().create(level);
            if (vehicle == null) {
                return Optional.empty();
            }
            vehicle.setVehicleType(vehType, materialLevel);
            vehicle.setInitialHealth();
            return Optional.of(vehicle);
        }
        return Optional.empty();
    }

    private static List<ItemStack> displayItemCache = null;

    public static List<ItemStack> getCreativeDisplayItems() {
        if (displayItemCache != null) {
            return displayItemCache;
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (IVehicleType type : vehicleTypes) {
            if (type == null || type.getMaterialType() == null || !type.isEnabled()) {
                continue;
            }
            for (int i = 0; i < type.getMaterialType().getNumOfLevels(); i++) {
                stacks.add(type.getStackForLevel(i));
            }
        }
        displayItemCache = stacks;
        return stacks;
    }

    public static void clearDisplayCache() {
        displayItemCache = null;
    }

    @Override
    public boolean moveRiderWithTurret() {
        return this.riderMovesWithTurret;
    }

    @Override
    public float getTurretPosX() {
        return turretHorizontalOffset;
    }

    @Override
    public float getTurretPosY() {
        return turretVerticalOffset;
    }

    @Override
    public float getTurretPosZ() {
        return turretForwardsOffset;
    }

    @Override
    public String getIconTexture() {
        return "warhost:vehicle/" + iconTexture;
    }

    @Override
    public String toString() {
        return "AWVehicleType: " + this.displayName;
    }

    @Override
    public void setBaseHealth(float val) {
        this.baseHealth = Math.max(val, 0);
    }

    @Override
    public void setBaseForwardSpeed(float val) {
        this.baseForwardSpeed = Math.max(val, 0);
    }

    @Override
    public void setBaseStrafeSpeed(float val) {
        this.baseStrafeSpeed = Math.max(val, 0);
    }

    @Override
    public void setBasePitchMin(float val) {
        if (val > 90) {
            val = 90;
        }
        if (val < 0) {
            val = 0;
        }
        this.basePitchMin = val;
    }

    @Override
    public void setBasePitchMax(float val) {
        if (val > 90) {
            val = 90;
        }
        if (val < 0) {
            val = 0;
        }
        this.basePitchMax = val;
    }

    @Override
    public void setBaseTurretRotationAmount(float val) {
        if (val > 180) {
            val = 180.f;
        }
        if (val < 0) {
            val = 0.f;
        }
        this.turretRotationMax = val;
    }

    @Override
    public void setBaseMissileVelocity(float val) {
        this.baseMissileVelocityMax = Math.max(val, 0);
    }

    @Override
    public void setBaseAccuracy(float val) {
        if (val < 0) {
            val = 0.f;
        }
        if (val > 1.f) {
            val = 1.f;
        }
        this.accuracy = val;
    }

    @Override
    public boolean isEnabledForLoot() {
        return this.enabledForLoot;
    }

    @Override
    public boolean isEnabledForCrafting() {
        return this.enabledForCrafting;
    }

    @Override
    public void setEnabledForLoot(boolean val) {
        this.enabledForLoot = val;
    }

    @Override
    public void playReloadSound(VehicleBase vehicleBase) {
    }

    @Override
    public void playFiringSound(VehicleBase vehicleBase) {
    }
}
