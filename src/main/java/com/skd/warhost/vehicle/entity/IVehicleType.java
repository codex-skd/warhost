package com.skd.warhost.vehicle.entity;

import com.skd.warhost.vehicle.armors.IVehicleArmor;
import com.skd.warhost.vehicle.entity.materials.IVehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.upgrades.IVehicleUpgradeType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface IVehicleType {
    float getWidth();

    float getHeight();

    float getBaseWeight();

    float getBaseHealth();

    void setBaseHealth(float val);

    float getBaseForwardSpeed();

    void setBaseForwardSpeed(float val);

    float getBaseStrafeSpeed();

    void setBaseStrafeSpeed(float val);

    float getBasePitchMin();

    void setBasePitchMin(float val);

    float getBasePitchMax();

    void setBasePitchMax(float val);

    float getBaseTurretRotationAmount();

    void setBaseTurretRotationAmount(float val);

    float getBaseMissileVelocityMax();

    void setBaseMissileVelocity(float val);

    float getBaseAccuracy();

    void setBaseAccuracy(float val);

    ResourceLocation getTextureForMaterialLevel(int level);

    String getDisplayName();

    String getLocalizedName();

    List<String> getDisplayTooltip();

    int getGlobalVehicleType();

    IVehicleMaterial getMaterialType();

    boolean isMountable();

    boolean isDrivable();

    boolean isCombatEngine();

    boolean canSoldiersPilot();

    boolean canAdjustYaw();

    boolean canAdjustPitch();

    boolean canAdjustPower();

    float getMissileForwardsOffset();

    float getMissileHorizontalOffset();

    float getMissileVerticalOffset();

    float getTurretPosX();

    float getTurretPosY();

    float getTurretPosZ();

    float getRiderForwardsOffset();

    float getRiderHorizontalOffset();

    float getRiderVerticalOffest();

    float getMinAttackDistance();

    boolean shouldRiderSit();

    boolean moveRiderWithTurret();

    boolean isAmmoValidForInventory(IAmmo ammo);

    boolean isUpgradeValid(IVehicleUpgradeType upgrade);

    boolean isArmorValid(IVehicleArmor armor);

    List<IAmmo> getValidAmmoTypes();

    List<IVehicleUpgradeType> getValidUpgrades();

    List<IVehicleArmor> getValidArmors();

    int getStorageBaySize();

    int getAmmoBaySize();

    int getArmorBaySize();

    int getUpgradeBaySize();

    float getMaxMissileWeight();

    ItemStack getStackForLevel(int level);

    IAmmo getAmmoForSoldierRank(int rank);

    String getIconTexture();

    VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh);

    VehicleMovementType getMovementType();

    void setEnabled(boolean val);

    boolean isEnabled();

    void playReloadSound(VehicleBase vehicleBase);

    void playFiringSound(VehicleBase vehicleBase);

    boolean isEnabledForLoot();

    boolean isEnabledForCrafting();

    void setEnabledForLoot(boolean val);

    String getConfigName();
}
