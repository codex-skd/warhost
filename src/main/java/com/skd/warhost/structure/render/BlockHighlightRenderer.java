package com.skd.warhost.structure.render;

import com.skd.warhost.structure.util.BlockHighlightInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderLevelStageEvent;

/** Renders the single-block highlight sent by PacketHighlightBlock. */
@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BlockHighlightRenderer {
    private static BlockHighlightInfo info;
    private static long expiresAt;

    public static void setBlockHighlightInfo(BlockHighlightInfo blockHighlightInfo) {
        info = blockHighlightInfo;
        expiresAt = System.currentTimeMillis() + Math.max(1, blockHighlightInfo.getDuration()) * 50L;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || info == null) {
            return;
        }
        if (System.currentTimeMillis() > expiresAt) {
            info = null;
            return;
        }
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(event.getPoseStack());
        Vec3 camera = event.getCamera().getPosition();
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

    private BlockHighlightRenderer() {
    }
}
