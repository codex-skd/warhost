package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.structure.event.IBoxRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.world.phys.Vec3;

/** Draws held-item preview boxes (1.12 StructureBoundingBoxRenderer). */
public final class StructureBoxRenderer {
    public static void onRenderLevel(WorldRenderContext context) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        PoseStack poseStack = context.matrixStack();
        Vec3 camera = context.camera().getPosition();
        var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.isEmpty() && stack.getItem() instanceof IBoxRenderer renderer) {
                renderer.renderBox(player, hand, stack, poseStack, consumer, camera, partialTick);
            }
        }
        poseStack.popPose();
        bufferSource.endBatch(RenderType.lines());
    }

    public static void registerEvents() {
        WorldRenderEvents.AFTER_ENTITIES.register(StructureBoxRenderer::onRenderLevel);
    }

    private StructureBoxRenderer() {
    }
}
