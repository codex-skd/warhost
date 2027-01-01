package com.skd.warhost.vehicle.render.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.vehicle.entity.VehicleBase;

public abstract class RenderVehicleBase {
    public abstract void renderVehicle(VehicleBase entity, PoseStack pose, VertexConsumer buffer, int light, int overlay, float yaw, float partialTicks);
}
