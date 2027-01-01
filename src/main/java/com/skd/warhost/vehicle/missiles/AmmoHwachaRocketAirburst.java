package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.registry.AmmoRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoHwachaRocketAirburst extends Ammo {
    public AmmoHwachaRocketAirburst() {
        super("ammo_hwacha_rocket_airburst");
        this.entityDamage = 0;
        this.vehicleDamage = 0;
        this.isArrow = true;
        this.isPersistent = false;
        this.isRocket = true;
        this.isProximityAmmo = true;
        this.groundProximity = 12.f;
        this.entityProximity = 10f;
        this.ammoWeight = 1.4f;
        this.renderScale = 0.2f;
        this.configName = "hwacha_rocket_airburst";
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            this.spawnAirBurst(level, x, y, z, 10, AmmoRegistry.ammoBallShot, 4, missile.getShooterLiving());
            missile.discard();
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            this.spawnAirBurst(level, x, y, z, 10, AmmoRegistry.ammoBallShot, 4, missile.getShooterLiving());
            missile.discard();
        }
    }
}
