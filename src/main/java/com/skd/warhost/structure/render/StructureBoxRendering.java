package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Minimal line-box helper for the structure overlays. */
public final class StructureBoxRendering {
    private StructureBoxRendering() {
    }

    public static void drawBox(PoseStack poseStack, VertexConsumer consumer, AABB box, Vec3 camera, float red, float green, float blue) {
        Matrix4f matrix = poseStack.last().pose();
        float x1 = (float) (box.minX - camera.x);
        float y1 = (float) (box.minY - camera.y);
        float z1 = (float) (box.minZ - camera.z);
        float x2 = (float) (box.maxX - camera.x);
        float y2 = (float) (box.maxY - camera.y);
        float z2 = (float) (box.maxZ - camera.z);
        line(consumer, matrix, x1, y1, z1, x2, y1, z1, red, green, blue);
        line(consumer, matrix, x2, y1, z1, x2, y1, z2, red, green, blue);
        line(consumer, matrix, x2, y1, z2, x1, y1, z2, red, green, blue);
        line(consumer, matrix, x1, y1, z2, x1, y1, z1, red, green, blue);
        line(consumer, matrix, x1, y2, z1, x2, y2, z1, red, green, blue);
        line(consumer, matrix, x2, y2, z1, x2, y2, z2, red, green, blue);
        line(consumer, matrix, x2, y2, z2, x1, y2, z2, red, green, blue);
        line(consumer, matrix, x1, y2, z2, x1, y2, z1, red, green, blue);
        line(consumer, matrix, x1, y1, z1, x1, y2, z1, red, green, blue);
        line(consumer, matrix, x2, y1, z1, x2, y2, z1, red, green, blue);
        line(consumer, matrix, x2, y1, z2, x2, y2, z2, red, green, blue);
        line(consumer, matrix, x1, y1, z2, x1, y2, z2, red, green, blue);
    }

    private static void line(VertexConsumer consumer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2,
                             float red, float green, float blue) {
        consumer.addVertex(matrix, x1, y1, z1).setColor(red, green, blue, 1f).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, x2, y2, z2).setColor(red, green, blue, 1f).setNormal(0f, 1f, 0f);
    }
}
