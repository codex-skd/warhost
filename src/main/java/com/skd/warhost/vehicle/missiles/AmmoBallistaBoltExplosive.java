package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AmmoBallistaBoltExplosive extends Ammo {
    public AmmoBallistaBoltExplosive() {
        super("ammo_ballista_bolt_explosive");
        this.ammoWeight = 2.6f;
        this.renderScale = 0.3f;
        this.vehicleDamage = AWVehicleStatics.vehicleStats.ammoBallistaBoltExplosiveDamage;
        this.entityDamage = AWVehicleStatics.vehicleStats.ammoBallistaBoltExplosiveDamage;
        this.isArrow = true;
        this.isRocket = false;
        this.isPersistent = false;
        this.configName = "ballist_bolt_explosive";
        this.modelTexture = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/ammo/arrow_wood.png");
    }

    @Override
    public void onImpactWorld(Level level, float x, float y, float z, MissileBase missile, BlockHitResult hit) {
        if (!level.isClientSide()) {
            Vec3 dirVec = new Vec3(hit.getDirection().getStepX(), hit.getDirection().getStepY(), hit.getDirection().getStepZ());
            Vec3 hitVec = hit.getLocation().add(dirVec.x * 0.2d, dirVec.y * 0.2d, dirVec.z * 0.2d);
            createExplosion(level, missile, (float) hitVec.x, (float) hitVec.y, (float) hitVec.z, 0.8f);
        }
    }

    @Override
    public void onImpactEntity(Level level, Entity ent, float x, float y, float z, MissileBase missile) {
        if (!level.isClientSide()) {
            ent.hurt(DamageType.causeEntityMissileDamage(level, missile.getShooterLiving(), false, true), this.getEntityDamage());
            ent.setRemainingFireTicks(60);
            createExplosion(level, missile, x, y, z, 1.2f);
        }
    }
}
