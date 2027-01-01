package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoCanisterShot extends Ammo {
    public AmmoCanisterShot(int weight) {
        super("ammo_canister_shot_" + weight);
        this.ammoWeight = weight;
        float scaleFactor = weight + 45.f;
        this.renderScale = (weight / scaleFactor) * 2;
        this.configName = "canister_shot_" + weight;
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/ammo_stone_shot.png");
        this.entityDamage = AWVehicleStatics.vehicleStats.ammoCanisterDamage;
        this.vehicleDamage = AWVehicleStatics.vehicleStats.ammoCanisterDamage;
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            spawnGroundBurst(level, hit, 10, AmmoRegistry.ammoBallIronShot, (int) ammoWeight, 35, missile.getShooterLiving());
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            spawnAirBurst(level, (float) ent.getX(), (float) ent.getY() + ent.getBbHeight(), (float) ent.getZ(),
                    10, AmmoRegistry.ammoBallIronShot, (int) ammoWeight, missile.getShooterLiving());
        }
    }
}
