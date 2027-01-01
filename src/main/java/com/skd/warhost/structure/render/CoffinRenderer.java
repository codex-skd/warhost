package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.warhost.structure.block.BlockCoffin;
import com.skd.warhost.structure.block.BlockStoneCoffin;
import com.skd.warhost.structure.block.BlockWoodenCoffin;
import com.skd.warhost.structure.model.ModelStoneCoffin;
import com.skd.warhost.structure.model.ModelWoodenCoffin;
import com.skd.warhost.structure.tile.TileCoffin;
import com.skd.warhost.structure.tile.TileStoneCoffin;
import com.skd.warhost.structure.tile.TileWoodenCoffin;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;

public class CoffinRenderer<T extends TileCoffin> implements BlockEntityRenderer<T> {
    private static final Map<BlockCoffin.IVariant, ResourceLocation> TEXTURES = new HashMap<>();

    static {
        for (BlockWoodenCoffin.Variant variant : BlockWoodenCoffin.Variant.values()) {
            TEXTURES.put(variant, ResourceLocation.fromNamespaceAndPath("warhost",
                    "textures/model/structure/coffin_" + variant.getName() + ".png"));
        }
        for (BlockStoneCoffin.Variant variant : BlockStoneCoffin.Variant.values()) {
            TEXTURES.put(variant, ResourceLocation.fromNamespaceAndPath("warhost",
                    "textures/model/structure/stone_coffin_" + variant.getName() + ".png"));
        }
    }

    private final ModelWoodenCoffin woodenModel = new ModelWoodenCoffin();
    private final ModelStoneCoffin stoneModel = new ModelStoneCoffin();

    public CoffinRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = tile.getBlockState();
        if (!(state.getBlock() instanceof BlockCoffin<?>) || state.getValue(BlockCoffin.INVISIBLE)) {
            return;
        }
        BlockCoffin.CoffinDirection direction = tile.getDirection();
        float lidAngle = tile.getPrevLidAngle() + (tile.getLidAngle() - tile.getPrevLidAngle()) * partialTick;
        boolean upright = tile instanceof TileWoodenCoffin wooden && wooden.getUpright();
        boolean stone = tile instanceof TileStoneCoffin;
        float yaw = -direction.getRotationAngle() + (upright ? 180f : 0f);

        poseStack.pushPose();
        poseStack.translate(0.5d, 0d, 0.5d);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(1f, -1f, 1f);
        if (upright) {
            poseStack.translate(0d, -0.5d, -0.5d);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90f));
        }

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURES.get(tile.getVariant())));
        float lidRadians = (float) Math.toRadians(lidAngle);
        if (stone) {
            stoneModel.lid.rotateAngleY = lidRadians;
            stoneModel.render(poseStack, consumer, packedLight, packedOverlay);
            woodenModel.lid.rotateAngleY = 0f;
        } else {
            woodenModel.lid.rotateAngleY = lidRadians;
            woodenModel.render(poseStack, consumer, packedLight, packedOverlay);
            stoneModel.lid.rotateAngleY = 0f;
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(T tile) {
        return true;
    }

    public AABB getRenderBoundingBox(T tile) {
        if (tile.getBlockState().getValue(BlockCoffin.INVISIBLE)) {
            return new AABB(tile.getBlockPos());
        }
        return tile.getRenderBoundingBox().inflate(0.25d);
    }
}
