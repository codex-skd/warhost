package com.skd.warhost.vehicle.missiles;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoBallShot extends Ammo {
    public AmmoBallShot() {
        super("ammo_ball_shot");
        renderScale = 0.15f;
        ammoWeight = 1.f;
        entityDamage = 5;
        vehicleDamage = 5;
        isPersistent = false;
        isCraftable = false;
        configName = "ball_shot";
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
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
