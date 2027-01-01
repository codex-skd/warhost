package com.skd.warhost.core.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.function.BiFunction;

public class RayTraceUtils {

    @Nullable
    public static HitResult getPlayerTarget(Player player, float range, float border) {
        HashSet<Entity> excluded = new HashSet<>();
        excluded.add(player);
        if (player.getVehicle() != null) {
            excluded.add(player.getVehicle());
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(range));
        return tracePath(player.level(), eye.x, eye.y, eye.z, end.x, end.y, end.z, border, excluded);
    }

    @Nullable
    public static HitResult tracePathWithYawPitch(Level world, float x, float y, float z, float yaw, float pitch, float range, float borderSize, HashSet<Entity> excluded) {
        float tx = x + (Trig.sinDegrees(yaw + 180) * range * Trig.cosDegrees(pitch));
        float ty = (-Trig.sinDegrees(pitch) * range) + y;
        float tz = z + (Trig.cosDegrees(yaw) * range * Trig.cosDegrees(pitch));
        return tracePath(world, x, y, z, tx, ty, tz, borderSize, excluded);
    }

    @Nullable
    public static HitResult tracePath(Level world, double x, double y, double z, double tx, double ty, double tz, float borderSize, HashSet<Entity> excluded) {
        Vec3 startVec = new Vec3(x, y, z);
        Vec3 endVec = new Vec3(tx, ty, tz);
        AABB bb = new AABB(startVec, endVec).inflate(borderSize);
        List<Entity> allEntities = world.getEntities((Entity) null, bb, Entity::isPickable);
        Entity closestHitEntity = null;
        double closestHit = Double.POSITIVE_INFINITY;
        for (Entity ent : allEntities) {
            if (!excluded.contains(ent)) {
                AABB entityBb = ent.getBoundingBox();
                var intercept = entityBb.inflate(ent.getPickRadius()).clip(startVec, endVec);
                if (intercept.isPresent()) {
                    double currentHit = intercept.get().distanceTo(startVec);
                    if (currentHit < closestHit || currentHit == 0) {
                        closestHit = currentHit;
                        closestHitEntity = ent;
                    }
                }
            }
        }
        if (closestHitEntity != null) {
            return new EntityHitResult(closestHitEntity);
        }
        BlockHitResult blockHit = world.clip(new ClipContext(startVec, endVec, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, (Entity) null));
        return blockHit.getType() == HitResult.Type.MISS ? null : blockHit;
    }

    @Nullable
    public static BlockHitResult raytraceMultiAABB(List<AABB> aabbs, net.minecraft.core.BlockPos pos, Vec3 start, Vec3 end) {
        BlockHitResult ret = null;
        double closestHit = Integer.MAX_VALUE;

        for (AABB axisalignedbb : aabbs) {
            BlockHitResult raytraceresult = rayTraceAABBIntercept(pos, start, end, axisalignedbb);
            if (raytraceresult != null) {
                double distance = raytraceresult.getLocation().distanceToSqr(start);
                if (distance < closestHit) {
                    ret = raytraceresult;
                    closestHit = distance;
                }
            }
        }

        return ret;
    }

    @Nullable
    public static <T> T raytraceMultiAABB(List<AABB> aabbs, net.minecraft.core.BlockPos pos, Vec3 start, Vec3 end, BiFunction<BlockHitResult, AABB, T> getValue) {
        T ret = null;
        double closestHit = Integer.MAX_VALUE;

        for (AABB axisalignedbb : aabbs) {
            BlockHitResult raytraceresult = rayTraceAABBIntercept(pos, start, end, axisalignedbb);
            if (raytraceresult != null) {
                double distance = raytraceresult.getLocation().distanceToSqr(start);
                if (distance < closestHit) {
                    ret = getValue.apply(raytraceresult, axisalignedbb);
                    closestHit = distance;
                }
            }
        }

        return ret;
    }

    @Nullable
    private static BlockHitResult rayTraceAABBIntercept(net.minecraft.core.BlockPos pos, Vec3 start, Vec3 end, AABB boundingBox) {
        Vec3 vecA = start.subtract(pos.getX(), pos.getY(), pos.getZ());
        Vec3 vecB = end.subtract(pos.getX(), pos.getY(), pos.getZ());
        var raytraceresult = boundingBox.clip(vecA, vecB);
        if (raytraceresult.isEmpty()) {
            return null;
        }
        Vec3 hit = raytraceresult.get().add(pos.getX(), pos.getY(), pos.getZ());
        return new BlockHitResult(hit, net.minecraft.core.Direction.getNearest(hit.subtract(start)).getOpposite(), pos, false);
    }

    public static AABB getSelectedBoundingBox(List<AABB> aabbs, net.minecraft.core.BlockPos pos, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(player.blockInteractionRange()));
        AABB axisAlignedBB = raytraceMultiAABB(aabbs, pos, start, end, (rtr, aabb) -> aabb);
        if (axisAlignedBB == null) {
            axisAlignedBB = aabbs.get(0);
        }
        return axisAlignedBB.move(pos);
    }
}
