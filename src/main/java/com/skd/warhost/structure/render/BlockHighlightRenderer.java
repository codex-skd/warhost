package com.skd.warhost.structure.render;

import com.skd.warhost.structure.util.BlockHighlightInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.world.phys.Vec3;

/** Renders the single-block highlight sent by PacketHighlightBlock. */
public final class BlockHighlightRenderer {
    private static BlockHighlightInfo info;
    private static long expiresAt;

    public static void setBlockHighlightInfo(BlockHighlightInfo blockHighlightInfo) {
        info = blockHighlightInfo;
        expiresAt = System.currentTimeMillis() + Math.max(1, blockHighlightInfo.getDuration()) * 50L;
    }

    public static void onRenderLevel(WorldRenderContext context) {
        if (info == null) {
            return;
        }
        if (System.currentTimeMillis() > expiresAt) {
            info = null;
            return;
        }
        var poseStack = context.matrixStack();
        Vec3 camera = context.camera().getPosition();
        var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        int color = info.getColor();
        float red = ((color >> 16) & 0xFF) / 255f;
        float green = ((color >> 8) & 0xFF) / 255f;
        float blue = (color & 0xFF) / 255f;
        StructureBoxRendering.drawBox(poseStack, consumer, new AABB(info.getPos()), camera, red, green, blue);
        poseStack.popPose();
        bufferSource.endBatch(RenderType.lines());
    }

    public static void registerEvents() {
        WorldRenderEvents.AFTER_ENTITIES.register(BlockHighlightRenderer::onRenderLevel);
    }

    private BlockHighlightRenderer() {
    }
}
