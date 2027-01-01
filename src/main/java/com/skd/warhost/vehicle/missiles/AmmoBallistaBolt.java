package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoBallistaBolt extends Ammo {
    public AmmoBallistaBolt() {
        super("ammo_ballista_bolt");
        ammoWeight = 2.f;
        renderScale = 0.3f;
        vehicleDamage = AWVehicleStatics.vehicleStats.ammoBallistaBoltDamage;
        entityDamage = AWVehicleStatics.vehicleStats.ammoBallistaBoltDamage;
        isArrow = true;
        isRocket = false;
        isPersistent = true;
        configName = "ballist_bolt";
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            level.playSound(null, x, y, z, AWVehicleSounds.BALLISTA_BOLT_HIT_GROUND.get(), SoundSource.AMBIENT, 2, 1);
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            level.playSound(null, x, y, z, AWVehicleSounds.BALLISTA_BOLT_HIT_ENTITY.get(), SoundSource.NEUTRAL, 2, 1);
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), false, false), getEntityDamage());
        }
    }
}
