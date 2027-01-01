package com.skd.warhost.vehicle.render.vehicle;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.model.ModelCatapultStandTurret;

public class RenderCatapultStandTurret extends RenderVehicleBase {

	ModelCatapultStandTurret model = new ModelCatapultStandTurret();

	public RenderCatapultStandTurret() {
	}

	@Override
	public void renderVehicle(VehicleBase veh, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float yaw, float tick) {
		VehicleFiringVarsHelper var = veh.firingVarsHelper;
		model.setTurretRotation(yaw - veh.localTurretRotation - tick * veh.currentTurretYawSpeed);
		model.setArmRotation(var.getVar1() + (tick * var.getVar2()));
		model.setCrankRotations(var.getVar3() + (tick * var.getVar4()));
		model.render(veh, pose, buffer, light, overlay, 0.0625f);
	}

}
