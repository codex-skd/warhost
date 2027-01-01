package com.skd.warhost.vehicle.missile;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class Missile extends Entity {
    protected Missile(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
    }

    public float getMissileGravity() {
        return 0.0f;
    }
}
