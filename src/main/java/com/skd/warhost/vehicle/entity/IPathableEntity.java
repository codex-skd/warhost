package com.skd.warhost.vehicle.entity;

import com.skd.warhost.vehicle.pathing.Node;
import net.minecraft.world.entity.Entity;

import java.util.List;

public interface IPathableEntity {
    void setPath(List<Node> path);

    void setMoveTo(double x, double y, double z, float moveSpeed);

    float getDefaultMoveSpeed();

    boolean isPathableEntityOnLadder();

    Entity getEntity();

    void onStuckDetected();
}
