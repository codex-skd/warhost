package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public interface IAmmo {
    ResourceLocation getRegistryName();

    int getEntityDamage();

    int getVehicleDamage();

    String getConfigName();

    boolean isEnabled();

    void setEnabled(boolean val);

    void setEntityDamage(int damage);

    void setVehicleDamage(int damage);

    ResourceLocation getModelTexture();

    IAmmo getSecondaryAmmoType();

    int getSecondaryAmmoTypeCount();

    boolean hasSecondaryAmmo();

    boolean isFlaming();

    boolean isAmmoValidFor(VehicleBase vehicle);

    boolean updateAsArrow();

    boolean isRocket();

    boolean isPersistent();

    boolean isPenetrating();

    boolean isProximityAmmo();

    boolean isAvailableAsItem();

    float entityProximity();

    float groundProximity();

    float getGravityFactor();

    float getAmmoWeight();

    float getRenderScale();

    void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit);

    void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile);
}
