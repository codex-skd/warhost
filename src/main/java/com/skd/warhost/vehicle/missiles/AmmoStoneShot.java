package com.skd.warhost.vehicle.missiles;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoStoneShot extends Ammo {
    public AmmoStoneShot(int weight) {
        super("ammo_stone_shot_" + weight);
        isPersistent = false;
        isArrow = false;
        isRocket = false;
        ammoWeight = weight;
        configName = "stone_shot_" + weight;
        entityDamage = weight;
        vehicleDamage = weight;
        float scaleFactor = weight + 45.f;
        renderScale = (weight / scaleFactor) * 2;
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        BlockPos origin = new BlockPos((int) x, (int) y, (int) z);
        float maxHardness = 5 + (ammoWeight * 0.2f + ammoWeight * 0.8f * level.random.nextFloat()) * 0.6f;
        breakAroundOnLevel(level, origin, origin, maxHardness);
        breakAroundOnLevel(level, origin, origin.above(), maxHardness);
        breakAroundOnLevel(level, origin, origin.below(), maxHardness);
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), false, false), getEntityDamage());
        }
    }
}
