package com.skd.warhost.vehicle.render.missile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.missiles.MissileBase;

public abstract class RenderMissileBase {
    public abstract void renderMissile(MissileBase missile, IAmmo ammo, PoseStack pose, VertexConsumer buffer,
                                       int light, int overlay, float partialTicks);
}
