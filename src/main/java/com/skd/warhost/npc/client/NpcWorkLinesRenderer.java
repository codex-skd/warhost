package com.skd.warhost.npc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.warhost.core.util.RenderTools;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.item.ItemOrders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.List;

/** 1.12 RenderWorkLines: ordered work/route points of the held order item. */
@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NpcWorkLinesRenderer {
    private NpcWorkLinesRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || !AWNPCStatics.renderWorkPoints) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ItemOrders)) {
            stack = player.getOffhandItem();
        }
        if (!(stack.getItem() instanceof ItemOrders orders)) {
            return;
        }
        List<BlockPos> positions = orders.getPositionsForRender(stack);
        if (positions.isEmpty()) {
            return;
        }
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(event.getPoseStack());
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);

        BlockPos previous = null;
        int index = 1;
        for (BlockPos point : positions) {
            com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer,
                    new AABB(point), Vec3.ZERO, 1.0F, 1.0F, 1.0F);
            renderText(poseStack, bufferSource, point.getX() + 0.5D, point.getY() + 1.5D, point.getZ() + 0.5D,
                    String.valueOf(index));
            if (previous != null) {
                Matrix4f matrix = poseStack.last().pose();
                consumer.addVertex(matrix, (float) (previous.getX() + 0.5D),
                                (float) (previous.getY() + 0.5D),
                                (float) (previous.getZ() + 0.5D))
                        .setColor(1.0F, 1.0F, 1.0F, 0.4F).setNormal(0.0F, 1.0F, 0.0F);
                consumer.addVertex(matrix, (float) (point.getX() + 0.5D),
                                (float) (point.getY() + 0.5D),
                                (float) (point.getZ() + 0.5D))
                        .setColor(1.0F, 1.0F, 1.0F, 0.4F).setNormal(0.0F, 1.0F, 0.0F);
            }
            previous = point;
            index++;
        }
        poseStack.popPose();
        bufferSource.endBatch(RenderType.lines());
    }

    private static void renderText(PoseStack poseStack, MultiBufferSource bufferSource, double x, double y, double z, String text) {
        Minecraft minecraft = Minecraft.getInstance();
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(minecraft.gameRenderer.getMainCamera().rotation());
        poseStack.scale(-0.025F, -0.025F, 0.025F);
        Matrix4f matrix = poseStack.last().pose();
        minecraft.font.drawInBatch(text, 0.0F, 0.0F, 0xffffffff, false, matrix, bufferSource,
                Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}
