package com.skd.warhost.vehicle.render.missile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.missiles.MissileBase;
import com.skd.warhost.vehicle.model.ModelArrow2;

public class RenderArrow extends RenderMissileBase {
    public final ModelArrow2 arrow2 = new ModelArrow2();

    @Override
    public void renderMissile(MissileBase missile, IAmmo ammo, PoseStack pose, VertexConsumer buffer,
                              int light, int overlay, float partialTicks) {
        arrow2.render(missile, pose, buffer, light, overlay, 0.0625f);
    }
}
