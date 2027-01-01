package com.skd.warhost.vehicle.init;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.missiles.MissileBase;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

public final class AWVehicleEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "warhost");

    public static final DeferredHolder<EntityType<?>, EntityType<VehicleBase>> VEHICLE = ENTITIES.register("vehicle",
            () -> EntityType.Builder.<VehicleBase>of(VehicleBase::new, MobCategory.MISC)
                    .sized(2.0f, 2.0f).clientTrackingRange(120).updateInterval(3).build("vehicle"));

    public static final DeferredHolder<EntityType<?>, EntityType<MissileBase>> MISSILE = ENTITIES.register("missile",
            () -> EntityType.Builder.<MissileBase>of(MissileBase::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f).clientTrackingRange(120).updateInterval(3).build("missile"));

    private AWVehicleEntities() {
    }
}
