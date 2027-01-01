package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelFlywheelStorage;
import com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 1.12 FlywheelStorageRenderer. */
public class FlywheelStorageRenderer extends BaseTorqueRenderer<TileFlywheelStorage> {
    private final ModelFlywheelStorage model = new ModelFlywheelStorage();

    public FlywheelStorageRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "flywheel_small");
    }

    @Override
    protected void renderModel(TileFlywheelStorage tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        model.wheel.rotateAngleY = tile.getRotation(partialTick);
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
