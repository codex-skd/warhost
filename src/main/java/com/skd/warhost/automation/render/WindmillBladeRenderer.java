package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelWindmillBlade;
import com.skd.warhost.automation.model.ModelWindmillBladeFurled;
import com.skd.warhost.automation.tile.torque.multiblock.TileWindmillBlade;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** 1.12 WindmillBladeRenderer. */
public class WindmillBladeRenderer extends BaseTorqueRenderer<TileWindmillBlade> {
    private final ModelWindmillBlade model = new ModelWindmillBlade();
    private final ModelWindmillBladeFurled furledModel = new ModelWindmillBladeFurled();

    public WindmillBladeRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "windmill_blade");
    }

    @Override
    protected Direction getFacing(TileWindmillBlade tile) {
        return tile.getRenderFront();
    }

    @Override
    protected ResourceLocation getTexture(TileWindmillBlade tile) {
        return texture(tile.getRenderKind() == TileWindmillBlade.BladeRenderKind.HUB ? "windmill_blade" : "windmill_blade_cube");
    }

    @Override
    protected void renderModel(TileWindmillBlade tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        TileWindmillBlade.BladeRenderKind kind = tile.getRenderKind();
        model.windmillShaft.rotateAngleZ = kind == TileWindmillBlade.BladeRenderKind.HUB ? tile.getRotation(partialTick) : 0f;
        if (kind == TileWindmillBlade.BladeRenderKind.HUB) {
            float scale = (2f * tile.getHubRadius() + 1f) / 5f;
            poseStack.pushPose();
            poseStack.translate(0d, -0.5d, 0d);
            poseStack.scale(scale, scale, 1f);
            poseStack.translate(0d, 0.5d, 0d);
            model.render(poseStack, consumer, packedLight, packedOverlay);
            poseStack.popPose();
        } else if (kind == TileWindmillBlade.BladeRenderKind.FURLED) {
            furledModel.render(poseStack, consumer, packedLight, packedOverlay);
        }
    }

    public AABB getRenderBoundingBox(TileWindmillBlade tile) {
        return tile.getRenderBoundingBox();
    }
}
