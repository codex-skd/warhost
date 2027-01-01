package com.skd.warhost.vehicle.model;

import com.skd.warhost.vehicle.model.VehicleModelBase;
import com.skd.warhost.vehicle.model.VehiclePart;



public class ModelShot extends VehicleModelBase<net.minecraft.world.entity.Entity> {

	VehiclePart Shape1;
	VehiclePart faceX;
	VehiclePart faceY;
	VehiclePart faceZ;
	VehiclePart roundX;
	VehiclePart roundY;
	VehiclePart roundZ;

	public ModelShot() {
		Shape1 = new VehiclePart(0, 0);
		Shape1.setTextureOffset(136, 0);
		Shape1.setTextureSize(256, 64);
		Shape1.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(Shape1, 0.0f, 0.0f, 0.0f);
		Shape1.addBox(-6.0f, -6.0f, -6.0f, 12, 12, 12);
		faceX = new VehiclePart(0, 0);
		faceX.setTextureOffset(48, 26);
		faceX.setTextureSize(256, 64);
		faceX.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(faceX, 0.0f, 0.0f, 0.0f);
		faceX.addBox(-8.0f, -5.079999923706055f, -5.079999923706055f, 16, 10, 10);
		Shape1.addChild(faceX);
		faceY = new VehiclePart(0, 0);
		faceY.setTextureOffset(0, 0);
		faceY.setTextureSize(256, 64);
		faceY.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(faceY, 0.0f, 0.0f, 0.0f);
		faceY.addBox(-5.079999923706055f, -8.0f, -5.039999961853027f, 10, 16, 10);
		Shape1.addChild(faceY);
		faceZ = new VehiclePart(0, 0);
		faceZ.setTextureOffset(40, 0);
		faceZ.setTextureSize(256, 64);
		faceZ.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(faceZ, 0.0f, 0.0f, 0.0f);
		faceZ.addBox(-5.039999961853027f, -5.039999961853027f, -8.0f, 10, 10, 16);
		Shape1.addChild(faceZ);
		roundX = new VehiclePart(0, 0);
		roundX.setTextureOffset(0, 26);
		roundX.setTextureSize(256, 64);
		roundX.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(roundX, 0.0f, 0.0f, 0.0f);
		roundX.addBox(-7.0f, -6.039999961853027f, -5.0f, 14, 12, 10);
		Shape1.addChild(roundX);
		roundY = new VehiclePart(0, 0);
		roundY.setTextureOffset(92, 0);
		roundY.setTextureSize(256, 64);
		roundY.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(roundY, 0.0f, 0.0f, 0.0f);
		roundY.addBox(-5.0f, -7.0f, -6.039999961853027f, 10, 14, 12);
		Shape1.addChild(roundY);
		roundZ = new VehiclePart(0, 0);
		roundZ.setTextureOffset(184, 0);
		roundZ.setTextureSize(256, 64);
		roundZ.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(roundZ, 0.0f, 0.0f, 0.0f);
		roundZ.addBox(-6.039999961853027f, -5.0f, -7.0f, 12, 10, 14);
		Shape1.addChild(roundZ);
	}

	@Override
	public void render(net.minecraft.world.entity.Entity entity, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float f6) {
		Shape1.render(pose, buffer, light, overlay, f6);
	}

	public void setPieceRotation(VehiclePart model, float x, float y, float z) {
		model.rotateAngleX = x;
		model.rotateAngleY = y;
		model.rotateAngleZ = z;
	}
}
