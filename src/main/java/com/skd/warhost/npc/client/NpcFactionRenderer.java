package com.skd.warhost.npc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** 1.12 RenderNpcFaction: applies the faction body size modifiers. */
public class NpcFactionRenderer extends NpcRenderer<NpcFaction> {
    public NpcFactionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void scale(NpcFaction npc, PoseStack poseStack, float partialTick) {
        float scale = npc.getRenderSizeModifier();
        float widthScale = npc.getWidthModifier();
        if (com.skd.warhost.core.util.MathUtils.epsilonEquals(scale, 1.0F)
                && com.skd.warhost.core.util.MathUtils.epsilonEquals(widthScale, 1.0F)) {
            return;
        }
        poseStack.scale(widthScale, scale, widthScale);
        if (npc.isPassenger() && scale < 1.0F
                && !(npc.getVehicle() instanceof net.minecraft.world.entity.animal.horse.AbstractHorse)) {
            float ratio = (1.0F - scale) * (1.0F - scale);
            poseStack.translate(0.0D, -3.0D * ratio, 0.0D);
        }
    }
}
