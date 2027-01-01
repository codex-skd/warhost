package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoHwachaRocket extends Ammo {
    public static final float BURN_TIME_FACTOR = 3.f;
    public static final float ACCELERATION_FACTOR = 0.01f;

    public AmmoHwachaRocket() {
        super("ammo_hwacha_rocket");
        this.entityDamage = AWVehicleStatics.vehicleStats.ammoHwachaRocketDamage;
        this.vehicleDamage = AWVehicleStatics.vehicleStats.ammoHwachaRocketDamage;
        this.isArrow = true;
        this.isPersistent = true;
        this.isRocket = true;
        this.ammoWeight = 1.f;
        this.renderScale = 0.2f;
        this.configName = "hwacha_rocket";
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), false, false), this.getEntityDamage());
        }
    }
}
