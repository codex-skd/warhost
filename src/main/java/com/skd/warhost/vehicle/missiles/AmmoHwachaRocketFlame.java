package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class AmmoHwachaRocketFlame extends Ammo {
    public AmmoHwachaRocketFlame() {
        super("ammo_hwacha_rocket_flame");
        this.entityDamage = AWVehicleStatics.vehicleStats.ammoHwachaRocketFlameDamage;
        this.vehicleDamage = AWVehicleStatics.vehicleStats.ammoHwachaRocketFlameDamage;
        this.isArrow = true;
        this.isPersistent = true;
        this.isRocket = true;
        this.isFlaming = true;
        this.ammoWeight = 1.1f;
        this.renderScale = 0.2f;
        this.configName = "hwacha_rocket_flame";
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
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
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), true, false), this.getEntityDamage());
            ent.setRemainingFireTicks(40);
        }
    }
}
