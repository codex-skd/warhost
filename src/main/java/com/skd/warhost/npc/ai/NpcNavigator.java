package com.skd.warhost.npc.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import org.jetbrains.annotations.Nullable;

/**
 * 1.21 port of the original {@code NpcNavigator}. The NPC paths through its mount when mounted,
 * matching the 1.12 implementation.
 */
public class NpcNavigator extends GroundPathNavigation {
    private final Mob entity;

    public NpcNavigator(Mob living, Level level) {
        super(living, level);
        this.entity = living;
        setCanOpenDoors(true);
        setCanPassDoors(true);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new NpcWalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    /** Original {@code setCanSwim}; 1.21 names it can-float. */
    public void setCanSwim(boolean value) {
        super.setCanFloat(value);
    }

    @Nullable
    @Override
    public Path createPath(BlockPos pos, int reachRange) {
        if (hasMount()) {
            return mountNavigation().createPath(pos, reachRange);
        }
        return super.createPath(pos, reachRange);
    }

    @Nullable
    @Override
    public Path createPath(Entity target, int reachRange) {
        if (hasMount()) {
            return mountNavigation().createPath(target, reachRange);
        }
        return super.createPath(target, reachRange);
    }

    @Override
    public boolean moveTo(@Nullable Path path, double speed) {
        if (hasMount()) {
            mountNavigation().moveTo(path, speed);
        }
        return super.moveTo(path, speed);
    }

    @Override
    public void stop() {
        if (hasMount()) {
            mountNavigation().stop();
        }
        super.stop();
    }

    @Override
    public void tick() {
        super.tick();
        if (!isDone() && hasMount()) {
            mountNavigation().tick();
        }
    }

    private boolean hasMount() {
        return entity.getVehicle() instanceof Mob;
    }

    private PathNavigation mountNavigation() {
        return ((Mob) entity.getVehicle()).getNavigation();
    }
}
