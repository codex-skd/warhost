package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelWaterwheelGenerator;
import com.skd.warhost.automation.tile.torque.TileWaterwheelGenerator;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** 1.12 WaterwheelGeneratorRenderer. */
public class WaterwheelGeneratorRenderer extends BaseTorqueRenderer<TileWaterwheelGenerator> {
    private final ModelWaterwheelGenerator model = new ModelWaterwheelGenerator();

    public WaterwheelGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "waterwheel_generator");
    }

    @Override
    protected void renderModel(TileWaterwheelGenerator tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        boolean behindIsAir = tile.getLevel() == null || tile.getLevel().getBlockState(tile.getBlockPos().relative(facing.getOpposite())).isAir();
        model.shaft.rotateAngleZ = tile.getClientOutputRotation(facing, partialTick);
        model.wheelAxle.rotateAngleZ = tile.getClientOutputRotation(facing.getOpposite(), partialTick);
        model.wheelAxle.showModel = behindIsAir;
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }

    public AABB getRenderBoundingBox(TileWaterwheelGenerator tile) {
        return tile.getRenderBoundingBox();
    }
}
