package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AmmoHwachaRocketExplosive extends Ammo {
    public AmmoHwachaRocketExplosive() {
        super("ammo_hwacha_rocket_explosive");
        this.entityDamage = AWVehicleStatics.vehicleStats.ammoHwachaRocketExplosiveDamage;
        this.vehicleDamage = AWVehicleStatics.vehicleStats.ammoHwachaRocketExplosiveDamage;
        this.isArrow = true;
        this.isPersistent = false;
        this.isRocket = true;
        this.ammoWeight = 1.3f;
        this.renderScale = 0.2f;
        this.configName = "hwacha_rocket_explosive";
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            Vec3 dirVec = new Vec3(hit.getDirection().getStepX(), hit.getDirection().getStepY(), hit.getDirection().getStepZ());
            Vec3 hitVec = hit.getLocation().add(dirVec.x * 0.2d, dirVec.y * 0.2d, dirVec.z * 0.2d);
            createExplosion(level, missile, (float) hitVec.x, (float) hitVec.y, (float) hitVec.z, 0.6f);
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), false, true), this.getEntityDamage());
            ent.setRemainingFireTicks(60);
            createExplosion(level, missile, x, y, z, 0.8f);
        }
    }
}
