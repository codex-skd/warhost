package com.skd.warhost.vehicle.missiles;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoIronBallShot extends Ammo {
    public AmmoIronBallShot() {
        super("ammo_iron_ball_shot");
        renderScale = 0.05f;
        ammoWeight = 1.f;
        entityDamage = 8;
        vehicleDamage = 8;
        configName = "iron_ball_shot";
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
        isCraftable = false;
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
