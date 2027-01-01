package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelHandCrankedGenerator;
import com.skd.warhost.automation.tile.torque.TileHandCrankedGenerator;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** 1.12 HandCrankedGeneratorRenderer. */
public class HandCrankedGeneratorRenderer extends BaseTorqueRenderer<TileHandCrankedGenerator> {
    private final ModelHandCrankedGenerator model = new ModelHandCrankedGenerator();

    public HandCrankedGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "hand_cranked_generator");
    }

    @Override
    protected void renderModel(TileHandCrankedGenerator tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        float rotation = tile.getClientOutputRotation(facing, partialTick);
        model.shaft.rotateAngleZ = rotation;
        model.handle.rotateAngleY = rotation;
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
