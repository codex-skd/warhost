package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoBallistaBoltFlame extends Ammo {
    public AmmoBallistaBoltFlame() {
        super("ammo_ballista_bolt_flame");
        ammoWeight = 2.2f;
        renderScale = 0.3f;
        vehicleDamage = AWVehicleStatics.vehicleStats.ammoBallistaBoltFlameDamage;
        entityDamage = AWVehicleStatics.vehicleStats.ammoBallistaBoltFlameDamage;
        isArrow = true;
        isRocket = false;
        isPersistent = true;
        isFlaming = true;
        configName = "ballist_bolt_flame";
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            igniteBlock(level, (int) x, (int) y + 2, (int) z, 5);
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            level.playSound(null, x, y, z, AWVehicleSounds.BALLISTA_BOLT_HIT_ENTITY.get(), SoundSource.NEUTRAL, 2, 1);
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), true, false), getEntityDamage());
            ent.setRemainingFireTicks(80);
        }
    }
}
