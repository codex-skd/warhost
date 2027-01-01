package com.skd.warhost.vehicle.render.vehicle;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.model.ModelTrebuchetStandTurret;

public class RenderTrebuchetStandTurret extends RenderVehicleBase {

	ModelTrebuchetStandTurret model = new ModelTrebuchetStandTurret();

	public RenderTrebuchetStandTurret() {
	}

	@Override
	public void renderVehicle(VehicleBase vehicle, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float yaw, float tick) {
		VehicleFiringVarsHelper var = vehicle.firingVarsHelper;
		model.setTurretRotation(yaw - vehicle.localTurretRotation - tick * vehicle.currentTurretYawSpeed);
		model.setArmRotations(var.getVar1() + tick * var.getVar2(), var.getVar3() + tick * var.getVar4());
		model.render(vehicle, pose, buffer, light, overlay, 0.0625f);
	}

}
