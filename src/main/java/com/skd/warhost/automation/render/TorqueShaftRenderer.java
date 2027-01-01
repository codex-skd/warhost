package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelTorqueShaft;
import com.skd.warhost.automation.tile.torque.TileTorqueShaft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** 1.12 TorqueShaftRenderer. */
public class TorqueShaftRenderer extends BaseTorqueRenderer<TileTorqueShaft> {
    private final ModelTorqueShaft model = new ModelTorqueShaft();

    public TorqueShaftRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "torque_shaft");
    }

    @Override
    protected void renderModel(TileTorqueShaft tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        Direction facing = tile.getPrimaryFacing();
        model.shaft.rotateAngleZ = tile.getClientOutputRotation(facing, partialTick);
        boolean frontLinked = isAlignedShaft(tile, facing);
        boolean backLinked = isAlignedShaft(tile, facing.getOpposite());
        model.linkF.showModel = frontLinked;
        model.gearFront.showModel = !frontLinked;
        model.linkB.showModel = backLinked;
        model.gearBack.showModel = !backLinked;
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }

    private static boolean isAlignedShaft(TileTorqueShaft tile, Direction direction) {
        if (tile.getLevel() == null) {
            return false;
        }
        return tile.getLevel().getBlockEntity(tile.getBlockPos().relative(direction)) instanceof TileTorqueShaft neighbor
                && neighbor.getPrimaryFacing().getAxis() == tile.getPrimaryFacing().getAxis();
    }
}
