package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.warhost.automation.block.BlockFlywheelStorage;
import com.skd.warhost.automation.tile.torque.TileTorqueBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Shared block entity renderer for the torque machine models. */
public abstract class BaseTorqueRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final String textureBase;

    protected BaseTorqueRenderer(BlockEntityRendererProvider.Context context, String textureBase) {
        this.textureBase = textureBase;
    }

    protected ResourceLocation getTexture(T tile) {
        return texture(textureBase + tierSuffix(tile));
    }

    protected static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/automation/" + name + ".png");
    }

    private static String tierSuffix(BlockEntity tile) {
        String name = tile.getClass().getSimpleName();
        if (name.contains("Heavy")) {
            return "_heavy";
        }
        if (name.contains("Medium")) {
            return "_medium";
        }
        if (name.contains("Light")) {
            return "_light";
        }
        if (tile.getBlockState().getBlock() instanceof BlockFlywheelStorage storage) {
            return "_" + storage.getTier().getSerializedName();
        }
        return "";
    }

    protected boolean rotatesWithFacing() {
        return true;
    }

    protected Direction getFacing(T tile) {
        return tile instanceof TileTorqueBase torque ? torque.getPrimaryFacing() : Direction.NORTH;
    }

    protected abstract void renderModel(T tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay);

    @Override
    public void render(T tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5d, 0.5d, 0.5d);
        if (rotatesWithFacing()) {
            turnToFacing(poseStack, getFacing(tile));
        }
        poseStack.mulPose(Axis.ZP.rotation((float) Math.PI));
        poseStack.translate(0d, 0.5d, 0d);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(getTexture(tile)));
        renderModel(tile, partialTick, poseStack, consumer, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void turnToFacing(PoseStack poseStack, Direction facing) {
        switch (facing) {
            case NORTH -> {
            }
            case SOUTH -> poseStack.mulPose(Axis.YP.rotation((float) Math.PI));
            case EAST -> poseStack.mulPose(Axis.YP.rotation((float) (-Math.PI * 0.5d)));
            case WEST -> poseStack.mulPose(Axis.YP.rotation((float) (Math.PI * 0.5d)));
            case UP -> poseStack.mulPose(Axis.XP.rotation((float) (Math.PI * 0.5d)));
            case DOWN -> poseStack.mulPose(Axis.XP.rotation((float) (-Math.PI * 0.5d)));
        }
    }

    @Override
    public boolean shouldRenderOffScreen(T blockEntity) {
        return false;
    }
}
