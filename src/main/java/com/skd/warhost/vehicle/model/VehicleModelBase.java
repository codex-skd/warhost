package com.skd.warhost.vehicle.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.entity.Entity;

public abstract class VehicleModelBase<T extends Entity> {
    public abstract void render(T entity, PoseStack pose, VertexConsumer buffer, int light, int overlay, float scale);

    public void setRotationAngles(float f1, float f2, float f3, float f4, float f5, float f6, T entity) {
    }
}
