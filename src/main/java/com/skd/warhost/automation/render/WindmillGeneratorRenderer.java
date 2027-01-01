package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelWindmillGenerator;
import com.skd.warhost.automation.tile.torque.TileWindmillController;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** 1.12 WindmillGeneratorRenderer. */
public class WindmillGeneratorRenderer extends BaseTorqueRenderer<TileWindmillController> {
    private final ModelWindmillGenerator model = new ModelWindmillGenerator();

    public WindmillGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "windmill_generator");
    }

    @Override
    protected void renderModel(TileWindmillController tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        model.shaft.rotateAngleZ = tile.getClientOutputRotation(facing, partialTick);
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
