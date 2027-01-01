package com.skd.warhost.vehicle.render.vehicle;

import net.minecraft.util.Mth;
import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.model.ModelChestCart;

public class RenderChestCart extends RenderVehicleBase {
	ModelChestCart model = new ModelChestCart();

	public RenderChestCart() {
	}

	@Override
	public void renderVehicle(VehicleBase vehicle, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float yaw, float tick) {
		model.setHitchAngle(Mth.abs(Trig.getVelocity(vehicle.getDeltaMovement().x, vehicle.getDeltaMovement().y, vehicle.getDeltaMovement().z)) > 0.02f ? 0.f : 25.f);
		float wheelAngle = vehicle.wheelRotation + (tick * (vehicle.wheelRotation - vehicle.wheelRotationPrev));
		model.setWheelRotations(wheelAngle, wheelAngle, wheelAngle, wheelAngle);
		model.render(vehicle, pose, buffer, light, overlay, 0.0625f);
	}

}
