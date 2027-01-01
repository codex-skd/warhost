package com.skd.warhost.vehicle.render.vehicle;

import net.minecraft.util.Mth;
import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.model.ModelHwacha;

public class RenderHwacha extends RenderVehicleBase {

	ModelHwacha model = new ModelHwacha();

	public RenderHwacha() {
	}

	@Override
	public void renderVehicle(VehicleBase vehicle, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float yaw, float tick) {
		VehicleFiringVarsHelper var = vehicle.firingVarsHelper;
		model.setModelPitch(Mth.abs(Trig.getVelocity(vehicle.getDeltaMovement().x, vehicle.getDeltaMovement().y, vehicle.getDeltaMovement().z)) > 0.02f ? -8 : -39);
		float wheelAngle = vehicle.wheelRotation + (tick * (vehicle.wheelRotation - vehicle.wheelRotationPrev));
		model.setWheelRotations(wheelAngle, wheelAngle, wheelAngle, wheelAngle);
		model.render(vehicle, pose, buffer, light, overlay, 0.0625f);
	}

}
