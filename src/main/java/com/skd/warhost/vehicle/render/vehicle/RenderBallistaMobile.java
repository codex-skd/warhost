package com.skd.warhost.vehicle.render.vehicle;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.model.ModelBallistaMobile;

public class RenderBallistaMobile extends RenderVehicleBase {

	ModelBallistaMobile model = new ModelBallistaMobile();

	public RenderBallistaMobile() {
	}

	@Override
	public void renderVehicle(VehicleBase veh, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float yaw, float tick) {
		VehicleFiringVarsHelper var = veh.firingVarsHelper;
		model.setTurretRotation(yaw - veh.localTurretRotation + (1 - tick) * veh.currentTurretYawSpeed, -veh.localTurretPitch + tick * veh.currentTurretPitchSpeed);
		model.setCrankRotations(var.getVar1() + (tick * var.getVar2()));
		model.setBowAndStringRotation(var.getVar3() + tick * var.getVar4(), var.getVar5() + tick * var.getVar6());
		model.setTriggerAngle(var.getVar7());
		float wheelAngle = veh.wheelRotation + (tick * (veh.wheelRotation - veh.wheelRotationPrev));
		model.setWheelRotations(wheelAngle, wheelAngle, wheelAngle, wheelAngle);
		model.render(veh, pose, buffer, light, overlay, 0.0625f);
	}

}
