package com.skd.warhost.vehicle.model;

import com.skd.warhost.vehicle.model.VehicleModelBase;
import com.skd.warhost.vehicle.model.VehiclePart;


import com.skd.warhost.core.util.Trig;

public class ModelArrow2 extends VehicleModelBase<net.minecraft.world.entity.Entity> {

	VehiclePart headPoint;
	VehiclePart shaft;
	VehiclePart socket;
	VehiclePart nock;
	VehiclePart vaneLong_0;
	VehiclePart vaneTall_0;
	VehiclePart vaneLong_1;
	VehiclePart vaneTall_1;
	VehiclePart vaneLong_2;
	VehiclePart vaneTall_2;
	VehiclePart vaneLong_3;
	VehiclePart vaneTall_3;
	VehiclePart tip0;
	VehiclePart tip1;
	VehiclePart tip2;

	public ModelArrow2() {
		headPoint = new VehiclePart(0, 0);
		headPoint.setTextureOffset(56, 0);
		headPoint.setTextureSize(256, 16);
		headPoint.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(headPoint, 0.0f, 0.0f, 0.0f);
		headPoint.addBox(-0.03999999910593033f, -1.0f, -2.0f, 80, 2, 4);
		shaft = new VehiclePart(0, 0);
		shaft.setTextureOffset(0, 10);
		shaft.setTextureSize(256, 16);
		shaft.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(shaft, 0.0f, 0.0f, 0.0f);
		shaft.addBox(0.0f, -2.0f, -1.0f, 80, 4, 2);
		headPoint.addChild(shaft);
		socket = new VehiclePart(0, 0);
		socket.setTextureOffset(16, 0);
		socket.setTextureSize(256, 16);
		socket.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(socket, 0.0f, 0.0f, 0.0f);
		socket.addBox(-1.0f, -2.5f, -2.5f, 7, 5, 5);
		headPoint.addChild(socket);
		nock = new VehiclePart(0, 0);
		nock.setTextureOffset(0, 0);
		nock.setTextureSize(256, 16);
		nock.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(nock, 0.0f, 0.0f, 0.0f);
		nock.addBox(78.0f, -2.5f, -2.5f, 3, 5, 5);
		headPoint.addChild(nock);
		vaneLong_0 = new VehiclePart(0, 0);
		vaneLong_0.setTextureOffset(176, 10);
		vaneLong_0.setTextureSize(256, 16);
		vaneLong_0.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneLong_0, 0.0f, 0.0f, 0.0f);
		vaneLong_0.addBox(62.0f, -4.0f, -0.5f, 14, 2, 1);
		headPoint.addChild(vaneLong_0);
		vaneTall_0 = new VehiclePart(0, 0);
		vaneTall_0.setTextureOffset(206, 10);
		vaneTall_0.setTextureSize(256, 16);
		vaneTall_0.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneTall_0, 0.0f, 0.0f, 0.0f);
		vaneTall_0.addBox(69.0f, -6.0f, -0.5f, 7, 2, 1);
		headPoint.addChild(vaneTall_0);
		vaneLong_1 = new VehiclePart(0, 0);
		vaneLong_1.setTextureOffset(176, 10);
		vaneLong_1.setTextureSize(256, 16);
		vaneLong_1.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneLong_1, 1.5707963705062866f, 0.0f, 0.0f);
		vaneLong_1.addBox(62.0f, -4.0f, -0.5f, 14, 2, 1);
		headPoint.addChild(vaneLong_1);
		vaneTall_1 = new VehiclePart(0, 0);
		vaneTall_1.setTextureOffset(206, 10);
		vaneTall_1.setTextureSize(256, 16);
		vaneTall_1.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneTall_1, 1.5707963705062866f, 0.0f, 0.0f);
		vaneTall_1.addBox(69.0f, -6.0f, -0.5f, 7, 2, 1);
		headPoint.addChild(vaneTall_1);
		vaneLong_2 = new VehiclePart(0, 0);
		vaneLong_2.setTextureOffset(176, 10);
		vaneLong_2.setTextureSize(256, 16);
		vaneLong_2.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneLong_2, 3.1415927410125732f, 0.0f, 0.0f);
		vaneLong_2.addBox(62.0f, -4.0f, -0.5f, 14, 2, 1);
		headPoint.addChild(vaneLong_2);
		vaneTall_2 = new VehiclePart(0, 0);
		vaneTall_2.setTextureOffset(206, 10);
		vaneTall_2.setTextureSize(256, 16);
		vaneTall_2.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneTall_2, 3.1415927410125732f, 0.0f, 0.0f);
		vaneTall_2.addBox(69.0f, -6.0f, -0.5f, 7, 2, 1);
		headPoint.addChild(vaneTall_2);
		vaneLong_3 = new VehiclePart(0, 0);
		vaneLong_3.setTextureOffset(176, 10);
		vaneLong_3.setTextureSize(256, 16);
		vaneLong_3.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneLong_3, 4.71238899230957f, 0.0f, 0.0f);
		vaneLong_3.addBox(62.0f, -4.0f, -0.5f, 14, 2, 1);
		headPoint.addChild(vaneLong_3);
		vaneTall_3 = new VehiclePart(0, 0);
		vaneTall_3.setTextureOffset(206, 10);
		vaneTall_3.setTextureSize(256, 16);
		vaneTall_3.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(vaneTall_3, 4.71238899230957f, 0.0f, 0.0f);
		vaneTall_3.addBox(69.0f, -6.0f, -0.5f, 7, 2, 1);
		headPoint.addChild(vaneTall_3);
		tip0 = new VehiclePart(0, 0);
		tip0.setTextureOffset(40, 0);
		tip0.setTextureSize(256, 16);
		tip0.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(tip0, 0.0f, 0.0f, 0.0f);
		tip0.addBox(-5.0f, -2.0f, -2.0f, 4, 4, 4);
		headPoint.addChild(tip0);
		tip1 = new VehiclePart(0, 0);
		tip1.setTextureOffset(164, 10);
		tip1.setTextureSize(256, 16);
		tip1.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(tip1, 0.0f, 0.0f, 0.0f);
		tip1.addBox(-8.0f, -1.5f, -1.5f, 3, 3, 3);
		headPoint.addChild(tip1);
		tip2 = new VehiclePart(0, 0);
		tip2.setTextureOffset(222, 10);
		tip2.setTextureSize(256, 16);
		tip2.setRotationPoint(0.0f, 0.0f, 0.0f);
		setPieceRotation(tip2, 0.0f, 0.0f, 0.0f);
		tip2.addBox(-10.0f, -0.5f, -0.5f, 2, 1, 1);
		headPoint.addChild(tip2);
	}

	@Override
	public void render(net.minecraft.world.entity.Entity entity, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float f6) {
		headPoint.render(pose, buffer, light, overlay, f6);
	}

	public void setPieceRotation(VehiclePart model, float x, float y, float z) {
		model.rotateAngleX = x;
		model.rotateAngleY = y;
		model.rotateAngleZ = z;
	}
}
