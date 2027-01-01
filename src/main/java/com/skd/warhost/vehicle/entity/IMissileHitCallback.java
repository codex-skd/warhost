package com.skd.warhost.vehicle.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public interface IMissileHitCallback {
    void onMissileImpact(Level level, double x, double y, double z);

    void onMissileImpactEntity(Level level, Entity entity);
}
