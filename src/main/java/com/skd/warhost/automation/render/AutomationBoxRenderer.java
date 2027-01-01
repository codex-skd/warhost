package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;

/** Small manual cuboid renderer used by the automation machines (replacement for the CCL models). */
public final class AutomationBoxRenderer {
    private AutomationBoxRenderer() {
    }

    public static void renderBox(PoseStack poseStack, VertexConsumer consumer, float minX, float minY, float minZ,
                                 float maxX, float maxY, float maxZ, int light) {
        Matrix4f matrix = poseStack.last().pose();
        quad(consumer, matrix, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, light);
        quad(consumer, matrix, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, light);
        quad(consumer, matrix, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, light);
        quad(consumer, matrix, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, light);
        quad(consumer, matrix, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, light);
        quad(consumer, matrix, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, light);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3, int light) {
        consumer.addVertex(matrix, x0, y0, z0).setColor(255, 255, 255, 255).setUv(0f, 1f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0f, 0f, 1f);
        consumer.addVertex(matrix, x1, y1, z1).setColor(255, 255, 255, 255).setUv(1f, 1f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0f, 0f, 1f);
        consumer.addVertex(matrix, x2, y2, z2).setColor(255, 255, 255, 255).setUv(1f, 0f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0f, 0f, 1f);
        consumer.addVertex(matrix, x3, y3, z3).setColor(255, 255, 255, 255).setUv(0f, 0f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0f, 0f, 1f);
    }
}
