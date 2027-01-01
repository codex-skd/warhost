package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.worksite.WorksiteBounded;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 1.12 WorksiteRenderer: draws the configured work bounds. */
public class WorksiteRenderer implements BlockEntityRenderer<WorksiteBounded> {
    public WorksiteRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WorksiteBounded worksite, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (!AWAutomationStatics.renderWorkBounds || !worksite.hasWorkBounds()) {
            return;
        }
        BlockPos min = worksite.getWorkBoundsMin();
        BlockPos max = worksite.getWorkBoundsMax();
        AABB box = new AABB(min.getX(), min.getY(), min.getZ(),
                max.getX() + 1d, max.getY() + 1d, max.getZ() + 1d)
                .move(-worksite.getBlockPos().getX(), -worksite.getBlockPos().getY(), -worksite.getBlockPos().getZ());
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer, box, Vec3.ZERO, 1f, 1f, 1f);
    }

    @Override
    public boolean shouldRenderOffScreen(WorksiteBounded blockEntity) {
        return true;
    }
}
