package com.skd.warhost.vehicle.missiles;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoArrow extends Ammo {
    public AmmoArrow() {
        super("ammo_arrow");
        ammoWeight = 1.f;
        renderScale = 0.2f;
        vehicleDamage = 8;
        entityDamage = 8;
        isArrow = true;
        isRocket = false;
        isPersistent = true;
        isCraftable = false;
        configName = "arrow";
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), false, false), getEntityDamage());
        }
    }
}
