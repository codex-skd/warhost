package com.skd.warhost.structure.render.statue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.structure.tile.EntityStatueInfo;
import com.skd.warhost.structure.tile.TileStatue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;

/** Renders statue entities or the built-in statue model with per-part transforms (1.12 StatueRenderer). */
public class StatueRenderer implements BlockEntityRenderer<TileStatue> {
    private final StatueModelBase model;

    public StatueRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new StatueModelBase(context.bakeLayer(StatueModelBase.LAYER));
    }

    @Override
    public void render(TileStatue statue, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        EntityStatueInfo info = statue.getEntityStatueInfo();
        int light = LevelRenderer.getLightColor(statue.getLevel(), statue.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5d, 0d, 0.5d);
        poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians(-statue.getFacing().toYRot())));
        EntityStatueInfo.Transform transform = info.getOverallTransform();
        poseStack.translate(transform.getOffsetX() / 16f, transform.getOffsetY() / 16f, transform.getOffsetZ() / 16f);
        poseStack.mulPose(new Quaternionf().rotateXYZ(transform.getRotationX(), transform.getRotationY(), transform.getRotationZ()));
        poseStack.scale(transform.getScale(), transform.getScale(), transform.getScale());

        if (info.getRenderType() == EntityStatueInfo.RenderType.ENTITY) {
            Entity entity = info.getRenderEntity(statue.getLevel()).orElse(null);
            if (entity != null) {
                EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
                dispatcher.render(entity, 0d, 0d, 0d, 0f, partialTick, poseStack, buffer, light);
            }
        } else {
            model.applyPartTransforms(info.getPartTransforms());
            model.renderToBuffer(poseStack, buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(getTexture(info))),
                    light, OverlayTexture.NO_OVERLAY, 0xffffffff);
        }
        poseStack.popPose();
    }

    private ResourceLocation getTexture(EntityStatueInfo info) {
        return StatueEntityRegistry.getStatueEntity(info.getStatueEntityName()).getTexture();
    }

    @Override
    public boolean shouldRenderOffScreen(TileStatue blockEntity) {
        return true;
    }
}
