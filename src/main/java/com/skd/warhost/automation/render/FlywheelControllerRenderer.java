package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelFlywheelController;
import com.skd.warhost.automation.tile.torque.TileFlywheelController;
import com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** 1.12 FlywheelControllerRenderer. */
public class FlywheelControllerRenderer extends BaseTorqueRenderer<TileFlywheelController> {
    private final ModelFlywheelController model = new ModelFlywheelController();

    public FlywheelControllerRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "flywheel_controller");
    }

    @Override
    protected void renderModel(TileFlywheelController tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        model.shaft.rotateAngleZ = tile.getClientOutputRotation(facing, partialTick);
        float flywheelRotation = 0f;
        if (tile.getLevel() != null && tile.getLevel().getBlockEntity(tile.getBlockPos().below()) instanceof TileFlywheelStorage storage) {
            flywheelRotation = storage.getRotation(partialTick);
        }
        model.spindle.rotateAngleY = flywheelRotation;
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
