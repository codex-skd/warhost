package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelStirlingGenerator;
import com.skd.warhost.automation.tile.torque.TileStirlingGenerator;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** 1.12 StirlingGeneratorRenderer. */
public class StirlingGeneratorRenderer extends BaseTorqueRenderer<TileStirlingGenerator> {
    private final ModelStirlingGenerator model = new ModelStirlingGenerator();

    public StirlingGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "stirling_generator");
    }

    @Override
    protected void renderModel(TileStirlingGenerator tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        model.shaft.rotateAngleZ = tile.getClientOutputRotation(facing, partialTick);
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
