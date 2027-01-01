package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelTorqueShaft;
import com.skd.warhost.automation.tile.torque.TileTorqueBase;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Shared animation renderer name from 1.12. */
public class TorqueAnimationRenderer<T extends TileTorqueBase> extends BaseTorqueRenderer<T> {
    private final ModelTorqueShaft model = new ModelTorqueShaft();

    public TorqueAnimationRenderer(BlockEntityRendererProvider.Context context, String textureBase) {
        super(context, textureBase);
    }

    @Override
    protected void renderModel(T tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        model.shaft.rotateAngleZ = tile.getClientOutputRotation(facing, partialTick);
        model.linkF.showModel = false;
        model.linkB.showModel = false;
        model.gearFront.showModel = true;
        model.gearBack.showModel = true;
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
