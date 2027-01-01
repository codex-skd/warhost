package com.skd.warhost.vehicle.missiles;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AmmoExplosiveShot extends Ammo {
    private final boolean bigExplosion;

    public AmmoExplosiveShot(int weight, boolean bigExplosion) {
        super("ammo_explosive_shot_" + weight + (bigExplosion ? "_big" : ""));
        this.ammoWeight = weight;
        this.bigExplosion = bigExplosion;
        this.entityDamage = weight;
        this.vehicleDamage = weight;
        float scaleFactor = weight + 45.f;
        this.renderScale = (weight / scaleFactor) * 2;
        this.configName = bigExplosion ? "high_explosive_" + weight : "explosive_" + weight;
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            Vec3 dirVec = new Vec3(hit.getDirection().getStepX(), hit.getDirection().getStepY(), hit.getDirection().getStepZ());
            Vec3 hitVec = hit.getLocation().add(dirVec.x * 0.2d, dirVec.y * 0.2d, dirVec.z * 0.2d);
            explode(level, (float) hitVec.x, (float) hitVec.y, (float) hitVec.z, missile);
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            explode(level, x, y, z, missile);
        }
    }

    private void explode(Level level, float x, float y, float z, MissileBase missile) {
        float maxPower = bigExplosion ? 7.f : 3.5f;
        float powerPercent = ammoWeight / 45.f;
        createExplosion(level, missile, x, y, z, maxPower * powerPercent);
    }
}
