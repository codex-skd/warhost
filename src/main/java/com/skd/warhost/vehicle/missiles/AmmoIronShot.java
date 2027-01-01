package com.skd.warhost.vehicle.missiles;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoIronShot extends Ammo {
    public AmmoIronShot(int weight, int damage) {
        super("ammo_iron_shot_" + weight);
        ammoWeight = weight;
        entityDamage = damage;
        vehicleDamage = damage;
        float scaleFactor = weight + 45.f;
        renderScale = (weight / scaleFactor) * 2;
        configName = "iron_shot_" + weight;
        modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (level.isClientSide()) {
            return;
        }
        BlockPos origin = new BlockPos((int) x, (int) y, (int) z);
        float maxHardness = 5 + (ammoWeight * 0.2f + ammoWeight * 0.8f * level.random.nextFloat());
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
