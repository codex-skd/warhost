package com.skd.warhost.vehicle.render.missile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.missiles.MissileBase;
import com.skd.warhost.vehicle.model.ModelShot;

public class RenderShot extends RenderMissileBase {
    public final ModelShot shot = new ModelShot();

    @Override
    public void renderMissile(MissileBase missile, IAmmo ammo, PoseStack pose, VertexConsumer buffer,
                              int light, int overlay, float partialTicks) {
        shot.render(missile, pose, buffer, light, overlay, 0.0625f);
    }
}
