package com.skd.warhost.structure.render;

import com.skd.warhost.structure.gamedata.ClientStructureMap;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the world-gen structure bounds for /awstructure showBoundingBoxes (1.12 StructureEntryBBRenderer). */
public final class StructureEntryBBRenderer {
    public static final String SHOW_BBS_TAG = "warhost:showBBs";
    private static final int BB_RENDER_RANGE = 200;

    public static void onRenderLevel(WorldRenderContext context) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.getTags().contains(SHOW_BBS_TAG)) {
            return;
        }
        var poseStack = context.matrixStack();
        Vec3 camera = context.camera().getPosition();
        var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        for (StructureEntry structure : ClientStructureMap.INSTANCE.getEntriesNear(player.level(),
                player.getBlockX(), player.getBlockZ(), BB_RENDER_RANGE / 16)) {
            StructureBB bb = structure.getBB();
            if (bb.getCenter().distSqr(player.blockPosition()) < BB_RENDER_RANGE * BB_RENDER_RANGE) {
                StructureBoxRendering.drawBox(poseStack, consumer,
                        new AABB(bb.min.getX(), bb.min.getY(), bb.min.getZ(), bb.max.getX() + 1, bb.max.getY() + 1, bb.max.getZ() + 1),
                        camera, 0f, 0f, 1f);
            }
        }
        poseStack.popPose();
        bufferSource.endBatch(RenderType.lines());
    }

    public static void registerEvents() {
        WorldRenderEvents.AFTER_ENTITIES.register(StructureEntryBBRenderer::onRenderLevel);
    }

    private StructureEntryBBRenderer() {
    }
}
