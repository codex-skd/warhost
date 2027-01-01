package com.skd.warhost.vehicle.pathing;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * A wrapper for a world object that validates nodes for the vehicle entity (width/height aware
 * validation is kept in PathWorldAccess; the original placed it in this class).
 */
public class PathWorldAccessEntity extends PathWorldAccess {
    private final Level world;
    private final Entity entity;

    public PathWorldAccessEntity(Level world, Entity entity) {
        super(world);
        this.world = world;
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    @Override
    public boolean isRemote() {
        return this.world.isClientSide();
    }
}
