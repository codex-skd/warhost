package com.skd.warhost.vehicle.missiles;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoFlameShot extends Ammo {
    public AmmoFlameShot(int weight) {
        super("ammo_flame_shot_" + weight);
        this.isPersistent = false;
        this.isArrow = false;
        this.isRocket = false;
        this.isFlaming = true;
        this.ammoWeight = weight;
        float scaleFactor = weight + 45.f;
        this.renderScale = (weight / scaleFactor) * 2;
        this.configName = "flame_shot_" + weight;
        this.vehicleDamage = 8;
        this.entityDamage = 8;
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            int bx = (int) x;
            int by = (int) y + 2;
            int bz = (int) z;
            this.igniteBlock(level, bx, by, bz, 5);
            if (this.ammoWeight >= 15) {
                this.igniteBlock(level, bx - 1, by, bz, 5);
                this.igniteBlock(level, bx + 1, by, bz, 5);
                this.igniteBlock(level, bx, by, bz - 1, 5);
                this.igniteBlock(level, bx, by, bz + 1, 5);
            }
            if (ammoWeight >= 30) {
                this.igniteBlock(level, bx - 1, by, bz - 1, 5);
                this.igniteBlock(level, bx - 1, by, bz + 1, 5);
                this.igniteBlock(level, bx + 1, by, bz - 1, 5);
                this.igniteBlock(level, bx + 1, by, bz + 1, 5);
                this.igniteBlock(level, bx - 2, by, bz, 5);
                this.igniteBlock(level, bx + 2, by, bz, 5);
                this.igniteBlock(level, bx, by, bz - 2, 5);
                this.igniteBlock(level, bx, by, bz + 2, 5);
            }
            if (ammoWeight >= 45) {
                this.igniteBlock(level, bx - 1, by, bz - 2, 5);
                this.igniteBlock(level, bx + 1, by, bz - 2, 5);
                this.igniteBlock(level, bx - 1, by, bz + 2, 5);
                this.igniteBlock(level, bx + 1, by, bz + 2, 5);
                this.igniteBlock(level, bx - 2, by, bz - 1, 5);
                this.igniteBlock(level, bx - 2, by, bz + 1, 5);
                this.igniteBlock(level, bx + 2, by, bz - 1, 5);
                this.igniteBlock(level, bx + 2, by, bz + 1, 5);
            }
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), true, false), this.getEntityDamage());
            ent.setRemainingFireTicks(60);
            onImpactWorld(level, x, y, z, missile, null);
        }
    }
}
