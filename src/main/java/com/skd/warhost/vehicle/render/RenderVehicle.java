package com.skd.warhost.vehicle.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.registry.VehicleRegistry;
import com.skd.warhost.vehicle.render.vehicle.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class RenderVehicle extends EntityRenderer<VehicleBase> {
    private final Map<IVehicleType, RenderVehicleBase> vehicleRenders = new HashMap<>();

    public RenderVehicle(EntityRendererProvider.Context context) {
        super(context);
        vehicleRenders.put(VehicleRegistry.CATAPULT_STAND_FIXED, new RenderCatapultStandFixed());
        vehicleRenders.put(VehicleRegistry.CATAPULT_STAND_TURRET, new RenderCatapultStandTurret());
        vehicleRenders.put(VehicleRegistry.CATAPULT_MOBILE_FIXED, new RenderCatapultMobileFixed());
        vehicleRenders.put(VehicleRegistry.CATAPULT_MOBILE_TURRET, new RenderCatapultMobileTurret());
        vehicleRenders.put(VehicleRegistry.BALLISTA_STAND_FIXED, new RenderBallistaStand());
        vehicleRenders.put(VehicleRegistry.BALLISTA_STAND_TURRET, new RenderBallistaStand());
        vehicleRenders.put(VehicleRegistry.BALLISTA_MOBILE_FIXED, new RenderBallistaMobile());
        vehicleRenders.put(VehicleRegistry.BALLISTA_MOBILE_TURRET, new RenderBallistaMobile());
        vehicleRenders.put(VehicleRegistry.BATTERING_RAM, new RenderBatteringRam());
        vehicleRenders.put(VehicleRegistry.CANNON_STAND_FIXED, new RenderCannonStandFixed());
        vehicleRenders.put(VehicleRegistry.CANNON_STAND_TURRET, new RenderCannonStandTurret());
        vehicleRenders.put(VehicleRegistry.CANNON_MOBILE_FIXED, new RenderCannonMobileFixed());
        vehicleRenders.put(VehicleRegistry.HWACHA, new RenderHwacha());
        vehicleRenders.put(VehicleRegistry.TREBUCHET_STAND_FIXED, new RenderTrebuchetStandFixed());
        vehicleRenders.put(VehicleRegistry.TREBUCHET_STAND_TURRET, new RenderTrebuchetStandTurret());
        vehicleRenders.put(VehicleRegistry.TREBUCHET_MOBILE_FIXED, new RenderTrebuchetMobileFixed());
        vehicleRenders.put(VehicleRegistry.TREBUCHET_LARGE, new RenderTrebuchetLarge());
        vehicleRenders.put(VehicleRegistry.CHEST_CART, new RenderChestCart());
        vehicleRenders.put(VehicleRegistry.BOAT_BALLISTA, new RenderBoatBallista());
        vehicleRenders.put(VehicleRegistry.BOAT_CATAPULT, new RenderBoatCatapult());
        vehicleRenders.put(VehicleRegistry.BOAT_TRANSPORT, new RenderBoatTransport());
    }

    @Override
    public void render(VehicleBase vehicle, float entityYaw, float partialTicks, PoseStack pose,
                       MultiBufferSource bufferSource, int packedLight) {
        RenderVehicleBase render = vehicleRenders.get(vehicle.vehicleType);
        if (render == null) {
            return;
        }
        ResourceLocation texture = vehicle.getTexture();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(entityYaw));
        pose.scale(-1, -1, 1);
        render.renderVehicle(vehicle, pose, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                entityYaw, partialTicks);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(VehicleBase entity) {
        return entity.getTexture();
    }
}
