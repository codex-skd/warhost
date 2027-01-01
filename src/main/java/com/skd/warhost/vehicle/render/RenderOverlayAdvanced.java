package com.skd.warhost.vehicle.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.missiles.AmmoHwachaRocket;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderLevelStageEvent;

@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RenderOverlayAdvanced {
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!AWVehicleStatics.clientSettings.renderAdvOverlay || mc.screen != null || mc.player == null
                || !(mc.player.getVehicle() instanceof VehicleBase vehicle)) {
            return;
        }
        Camera camera = event.getCamera();
        PoseStack pose = new PoseStack();
        pose.mulPose(event.getPoseStack());
        pose.pushPose();
        pose.translate(vehicle.getX() - camera.getPosition().x, vehicle.getY() - camera.getPosition().y,
                vehicle.getZ() - camera.getPosition().z);

        VertexConsumer lines = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        PoseStack.Pose last = pose.last();
        float partial = event.getPartialTick();
        drawStraightLine(lines, last, vehicle, partial);
        double speed = vehicle.localLaunchPower * 0.05d;
        double angle = 90 - vehicle.localTurretPitch - vehicle.getXRot();
        double yaw = vehicle.localTurretRotation + partial * vehicle.moveHelper.getRotationSpeed();
        double vH = -Trig.sinDegrees((float) angle) * speed;
        Vec3 acc = new Vec3(Trig.sinDegrees((float) yaw) * vH, Trig.cosDegrees((float) angle) * speed,
                Trig.cosDegrees((float) yaw) * vH);
        if (vehicle.ammoHelper.getCurrentAmmoType() != null && vehicle.ammoHelper.getCurrentAmmoType().isRocket()) {
            drawRocketPath(lines, last, vehicle, speed, acc);
        } else {
            drawNormalPath(lines, last, vehicle, acc);
        }
        pose.popPose();
        mc.renderBuffers().bufferSource().endBatch(RenderType.lines());
    }

    private static void drawStraightLine(VertexConsumer lines, PoseStack.Pose last, VehicleBase vehicle, float partial) {
        double x2 = -20 * Trig.sinDegrees(vehicle.getYRot() + partial * vehicle.moveHelper.getRotationSpeed());
        double z2 = -20 * Trig.cosDegrees(vehicle.getYRot() + partial * vehicle.moveHelper.getRotationSpeed());
        line(lines, last, 0, 0.12d, 0, x2, 0.12d, z2, 1f, 1f, 1f, 0.6f);
    }

    private static void drawNormalPath(VertexConsumer lines, PoseStack.Pose last, VehicleBase vehicle, Vec3 acc) {
        Vec3 offset = vehicle.getMissileOffset();
        double x = offset.x;
        double y = offset.y;
        double z = offset.z;
        double gravity = 9.81d * 0.05d * 0.05d;
        Vec3 adjusted = acc;
        double floorY = 0;
        if (vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR1
                || vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR2) {
            adjusted = adjusted.add(vehicle.getDeltaMovement());
            floorY = -vehicle.getY();
        }
        for (int i = 0; i < 400 && y >= floorY; i++) {
            double nx = x + adjusted.x;
            double ny = y + adjusted.y;
            double nz = z + adjusted.z;
            line(lines, last, x, y, z, nx, ny, nz, 1f, 0.4f, 0.4f, 0.4f);
            x = nx;
            y = ny;
            z = nz;
            adjusted = adjusted.add(0, -gravity, 0);
        }
    }

    private static void drawRocketPath(VertexConsumer lines, PoseStack.Pose last, VehicleBase vehicle, double speed, Vec3 acc) {
        int burnTime = (int) (speed * 20.f * AmmoHwachaRocket.BURN_TIME_FACTOR);
        Vec3 offset = vehicle.getMissileOffset();
        double x = offset.x;
        double y = offset.y;
        double z = offset.z;
        Vec3 adjusted = acc;
        double floorY = 0;
        if (vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR1
                || vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR2) {
            adjusted = adjusted.add(vehicle.getDeltaMovement());
            floorY = -vehicle.getY();
        }
        double xAcc = adjusted.x / speed * AmmoHwachaRocket.ACCELERATION_FACTOR;
        double yAcc = adjusted.y / speed * AmmoHwachaRocket.ACCELERATION_FACTOR;
        double zAcc = adjusted.z / speed * AmmoHwachaRocket.ACCELERATION_FACTOR;
        adjusted = new Vec3(xAcc, yAcc, zAcc);
        for (int i = 0; i < 400 && y >= floorY; i++) {
            double nx = x + adjusted.x;
            double ny = y + adjusted.y;
            double nz = z + adjusted.z;
            line(lines, last, x, y, z, nx, ny, nz, 1f, 0.4f, 0.4f, 0.4f);
            x = nx;
            y = ny;
            z = nz;
            if (burnTime > 0) {
                burnTime--;
                adjusted = adjusted.add(xAcc, yAcc, zAcc);
            } else {
                adjusted = adjusted.add(0, -9.81d * 0.05d * 0.05d, 0);
            }
        }
    }

    private static void line(VertexConsumer lines, PoseStack.Pose last, double x1, double y1, double z1,
                             double x2, double y2, double z2, float r, float g, float b, float a) {
        lines.addVertex(last.pose(), (float) x1, (float) y1, (float) z1).setColor(r, g, b, a)
                .setNormal(last, 0, 1, 0);
        lines.addVertex(last.pose(), (float) x2, (float) y2, (float) z2).setColor(r, g, b, a)
                .setNormal(last, 0, 1, 0);
    }
}
