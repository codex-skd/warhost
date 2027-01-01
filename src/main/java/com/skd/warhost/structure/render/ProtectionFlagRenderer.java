package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.structure.block.BlockFlag;
import com.skd.warhost.structure.tile.TileFlag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/**
 * Banner-shaped protection/decorative flag (1.12 ProtectionFlagRenderer).
 * Draws the vanilla standing-banner model with the faction banner texture
 * from {@code textures/entity/structure/banner/<name>.png}.
 */
public class ProtectionFlagRenderer<T extends TileFlag> implements BlockEntityRenderer<T> {
    private static final ResourceLocation FALLBACK = ResourceLocation.fromNamespaceAndPath("warhost", "textures/entity/structure/banner/good.png");

    private final ModelPart flag;
    private final ModelPart pole;
    private final ModelPart bar;

    public ProtectionFlagRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(ModelLayers.BANNER);
        this.flag = root.getChild("flag");
        this.pole = root.getChild("pole");
        this.bar = root.getChild("bar");
    }

    private static ResourceLocation textureFor(String name) {
        if (name != null && !name.isEmpty()) {
            String clean = name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_./-]", "_");
            ResourceLocation tex = ResourceLocation.fromNamespaceAndPath("warhost", "textures/entity/structure/banner/" + clean + ".png");
            if (Minecraft.getInstance().getResourceManager().getResource(tex).isPresent()) {
                return tex;
            }
        }
        return FALLBACK;
    }

    @Override
    public void render(T tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (tile.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(tile.getLevel(), tile.getBlockPos());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians(-tile.getBlockState().getValue(BlockFlag.ROTATION) * 22.5F)));
        poseStack.pushPose();
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(textureFor(tile.getName())));
        this.pole.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY);
        this.bar.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY);
        this.flag.xRot = 0.0F;
        this.flag.y = -32.0F;
        this.flag.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        poseStack.popPose();
    }
}
